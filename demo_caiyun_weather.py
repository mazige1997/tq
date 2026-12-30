# -*- coding: utf-8 -*-
"""
demo_caiyun_weather.py
演示如何调用 caiyun_weather.py 获取「天气情况」与「降水概率」，并额外演示天气卡（预警/逐小时/总结）。

用法：
    python demo_caiyun_weather.py                 # 默认北京
    python demo_caiyun_weather.py 121.47 31.23    # 上海（经度 纬度）
"""
import json
import sys

from caiyun_weather import (
    get_realtime, get_minutely, get_weather_card,
    parse_realtime, parse_minutely, parse_card,
)


def main():
    # 坐标：经度, 纬度
    lon = float(sys.argv[1]) if len(sys.argv) > 1 else 116.397
    lat = float(sys.argv[2]) if len(sys.argv) > 2 else 39.908

    print(f"查询坐标: 经度={lon}, 纬度={lat}\n")

    # 1) 天气情况（实况）
    print("【天气情况 / 实况】")
    print(json.dumps(parse_realtime(get_realtime(lon, lat)), ensure_ascii=False, indent=2))

    # 2) 降水概率（分钟级）
    print("\n【降水概率 / 分钟级】")
    print(json.dumps(parse_minutely(get_minutely(lon, lat)), ensure_ascii=False, indent=2))

    # 3) 天气卡：预警 + 逐小时 + 总结
    print("\n【天气卡（含预警/逐小时/总结）】")
    print(json.dumps(parse_card(get_weather_card(lon, lat)), ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
