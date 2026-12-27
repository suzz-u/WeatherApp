#!/usr/bin/env bash
set -euo pipefail

mkdir -p logs screenshots

ADB_PATH=$(command -v adb)
adb() {
    timeout 120 "$ADB_PATH" "$@"
}

dump_diagnostics() {
    local status=$?
    {
        echo "=== adb devices ==="
        adb devices || true
        echo
        echo "=== logcat ==="
        timeout 40 adb logcat -d -v time 2>&1 | tail -n 300 || true
    } > logs/diagnostics.txt 2>&1 || true
    if [ "$status" -ne 0 ]; then
        echo "Capture failed with exit $status; diagnostics written to logs/diagnostics.txt"
    fi
    exit "$status"
}
trap dump_diagnostics EXIT

ensure_device() {
    local attempt
    timeout 180 adb wait-for-device || return 1
    for attempt in 1 2 3 4 5 6; do
        if [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; then
            return 0
        fi
        sleep 5
    done
    echo "Emulator is not reachable any more"
    return 1
}

dump_ui() {
    adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || return 1
    adb shell cat /sdcard/ui.xml 2>/dev/null | tr '>' '\n'
}

bounds_of() {
    local dump="$1" needle="$2" node bounds numbers
    node=$(printf '%s\n' "$dump" | grep -E "(text|content-desc)=\"$needle\"" | head -n 1 || true)
    if [ -z "$node" ]; then
        node=$(printf '%s\n' "$dump" | grep -E "(text|content-desc)=\"[^\"]*$needle[^\"]*\"" | head -n 1 || true)
    fi
    [ -n "$node" ] || return 1
    bounds=$(echo "$node" | grep -o 'bounds="[^"]*"' | head -n 1 || true)
    numbers=($(echo "$bounds" | grep -o '[0-9][0-9]*'))
    [ "${#numbers[@]}" -ge 4 ] || return 1
    echo "${numbers[@]}"
}

center_of() {
    local numbers
    numbers=($(bounds_of "$@" 2>/dev/null)) || return 1
    echo $(( (numbers[0] + numbers[2]) / 2 )) $(( (numbers[1] + numbers[3]) / 2 ))
}

node_center() {
    local dump
    dump=$(dump_ui) || return 1
    center_of "$dump" "$1"
}

tap_node() {
    local center x y
    center=$(node_center "$1") || return 0
    read -r x y <<< "$center"
    echo "Tapping $1 at $x,$y"
    adb shell input tap "$x" "$y"
}

screencap() {
    local name="$1"
    adb shell screencap -p /sdcard/shot.png || return 1
    adb pull /sdcard/shot.png "screenshots/$name.png" >/dev/null || return 1
    echo "Captured $name.png"
}

scroll_until() {
    local needle="$1" attempt
    for attempt in $(seq 1 14); do
        if node_center "$needle" >/dev/null 2>&1; then
            return 0
        fi
        adb shell input swipe 540 1900 540 1100 350
        sleep 2
    done
    # The section may have been left above the list: look back up for it.
    for attempt in $(seq 1 20); do
        adb shell input swipe 540 1100 540 1900 350
        sleep 2
        if node_center "$needle" >/dev/null 2>&1; then
            return 0
        fi
    done
    echo "Section $needle never came into view"
    return 1
}

reset_size() {
    adb shell wm size reset
    sleep 5
}

wait_for_weather() {
    local attempt
    for attempt in 1 2 3 4 5 6 7 8; do
        if node_center "最高 / 最低" >/dev/null 2>&1; then
            return 0
        fi
        echo "Weather not loaded yet (attempt $attempt); retrying"
        tap_node "再試行"
        sleep 6
    done
    echo "Weather never loaded"
    return 1
}

lowest_y() {
    printf '%s\n' "$1" | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' \
        | grep -o '[0-9]*\]' | tr -d ']' | sort -n | tail -n 1
}

# A page, whole, in one picture: the display goes as tall as the emulator
# allows and is drawn at a smaller density, so the page fits from the status
# bar down to the update row with nothing cut.
whole_page() {
    local name="$1" density height dump bottom fit
    for density in 240 210 180 150; do
        adb shell wm density "$density" || true
        for height in 7200 6144 4096; do
            adb shell wm size "1080x$height" || true
            sleep 5
            echo "density $density, size 1080x$height: $(adb shell wm size | tr '\n' ' ') $(adb shell wm density | tr '\n' ' ')"
            wait_for_weather || continue
            dump=$(dump_ui) || dump=""
            bottom=$(bounds_of "$dump" "アプリを更新" 2>/dev/null | awk '{print $4}') || bottom=""
            echo "  update row at ${bottom:-nowhere}"
            if [ -n "$bottom" ]; then
                # Room for the bottom padding and the system navigation bar.
                fit=$((bottom + 200))
                if [ "$fit" -gt "$height" ]; then fit=$height; fi
                adb shell wm size "1080x$fit" || true
                sleep 5
                wait_for_weather || continue
                screencap "$name"
                adb shell wm size reset || true
                adb shell wm density reset || true
                sleep 5
                wait_for_weather || true
                return 0
            fi
        done
    done

    adb shell wm size reset || true
    adb shell wm density reset || true
    echo "The whole page did not fit the display"
    sleep 5
    wait_for_weather || true
    return 1
}

ensure_device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Keep emulator ANR dialogs out of the captured screenshots.
adb shell settings put global hide_error_dialogs 1 || true

adb shell am start -n com.example.weatherforecast/.MainActivity || true
sleep 20
wait_for_weather || true

whole_page home

# The search screen: search field, current location, morning notice, favourites
# and the popular cities fit on it as they are.
tap_node "都市を検索"
sleep 5
adb shell input text "London"
sleep 6
adb shell input keyevent 4
sleep 3
screencap search-results

# Star a city so the favourites section shows up.
tap_node "検索を閉じる"
sleep 3
tap_node "都市を検索"
sleep 5
tap_node "お気に入りに追加"
sleep 4
adb shell input keyevent 4
sleep 3
screencap favorites

# The settings, all in one place.
tap_node "検索を閉じる"
sleep 3
tap_node "設定"
sleep 3
screencap settings
tap_node "設定を閉じる"
sleep 3

# Day detail sheet.
tap_node "検索を閉じる"
sleep 3
scroll_until "7日間"
sleep 2
# A 7日間 header at the very bottom leaves 今日 out of the display: bring the
# day rows up before tapping one.
adb shell input swipe 540 1900 540 1300 350
sleep 2
tap_node "今日"
sleep 4
# The sheet is only there once its rows are in the dump; if the tap landed
# before the row was ready, ask again instead of pressing back on the page.
if ! node_center "降水量" >/dev/null 2>&1; then
    echo "Day sheet did not open; tapping 今日 again"
    adb shell input swipe 540 1900 540 1300 350
    sleep 2
    tap_node "今日"
    sleep 4
fi
if ! node_center "降水量" >/dev/null 2>&1; then
    echo "Day sheet never opened"
    exit 1
fi
screencap day
adb shell input keyevent 4
sleep 3

# The rain radar, as a screen of its own.
scroll_until "雨雲の動きを見る"
tap_node "雨雲の動きを見る"
sleep 10
if node_center "レーダーを取得できませんでした" >/dev/null 2>&1; then
    echo "Radar did not load; asking again"
    tap_node "再試行"
    sleep 10
fi
sleep 3
screencap radar
tap_node "レーダーを閉じる"
sleep 3

# Night theme: switch to New York, where it is just past midnight.
tap_node "都市を検索"
sleep 5
adb shell input keyevent 4
sleep 3
scroll_until "ニューヨーク"
tap_node "ニューヨーク"
sleep 10
wait_for_weather || true
whole_page night

# Hokkaido: December below zero, to see the cold end of the hourly steps.
tap_node "都市を検索"
sleep 5
adb shell input text "Sapporo"
sleep 6
adb shell input keyevent 4
sleep 3
scroll_until "札幌"
tap_node "札幌"
sleep 10
wait_for_weather || true
whole_page hokkaido

# Harbin: below zero all day, to see the cold figures and the short steps.
tap_node "都市を検索"
sleep 5
adb shell input text "Harbin"
sleep 6
adb shell input keyevent 4
sleep 3
scroll_until "ハルビン"
tap_node "ハルビン"
sleep 10
wait_for_weather || true
whole_page harbin

# The earlier cropped shots are replaced by these whole ones.
rm -f screenshots/metrics.png screenshots/insight.png screenshots/hourly.png \
    screenshots/chart.png screenshots/sun.png screenshots/wind.png \
    screenshots/week.png screenshots/past.png
