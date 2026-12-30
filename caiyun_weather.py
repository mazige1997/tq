# -*- coding: utf-8 -*-
"""
caiyun_weather.py
=================
彩云天气（com.nowcasting.activity）取数逻辑还原 —— 获取「天气情况」与「降水概率」。

逆向来源：
    APK: com.nowcasting.activity_7.63.1.apk
    域名: https://wrapper.cyapi.cn            (E5.m.f2412a)
    公开 token: Y2FpeXVuIGFuZHJpb2QgYXBp       (E5.c.f2080U4, base64("caiyun android api"))
    接口声明: com.nowcasting.repo.A

还原的关键端点（Retrofit 接口 A）：
    realtime : GET /v2.7/{token}/{lon,lat}/realtime
    minutely : GET /v2.7/{token}/{lon,lat}/minutely
    weather  : GET /v2.7/{token}/{lon,lat}/weather?granu=minutely,hourly&alert=true
                    &fields=skycon,precipitation,alert,radar,wind,tmp&unit=metric:v2

说明：经实测，接口只需 token（位于 URL path），无需额外鉴权头；
      坐标格式与 app 一致为 "经度,纬度" (lon,lat)。
"""

import json
import urllib.parse
import urllib.request

BASE = "https://wrapper.cyapi.cn"
# app 内置公开 token（E5.c.f2080U4）。如需个人 token 可替换为你自己的。
TOKEN = "Y2FpeXVuIGFuZHJpb2QgYXBp"
USER_AGENT = "okhttp/4.9.3"   # 与 app 保持一致的 UA，避免被网关拦截


# --------------------------------------------------------------------------
# 字典映射（与彩云约定一致）
# --------------------------------------------------------------------------

# 天气现象 skycon 代码 -> 中文描述
SKYCON_CN = {
    "CLEAR_DAY": "晴（白天）", "CLEAR_NIGHT": "晴（夜间）",
    "PARTLY_CLOUDY_DAY": "多云（白天）", "PARTLY_CLOUDY_NIGHT": "多云（夜间）",
    "CLOUDY": "阴",
    "LIGHT_HAZE": "轻度雾霾", "MODERATE_HAZE": "中度雾霾", "HEAVY_HAZE": "重度雾霾",
    "LIGHT_RAIN": "小雨", "MODERATE_RAIN": "中雨", "HEAVY_RAIN": "大雨",
    "STORM_RAIN": "暴雨",
    "FOG": "雾", "LIGHT_SNOW": "小雪", "MODERATE_SNOW": "中雪",
    "HEAVY_SNOW": "大雪", "STORM_SNOW": "暴雪",
    "DUST": "浮尘", "SAND": "沙尘", "WIND": "大风",
}

# 16 方位风向（度 -> 中文）
def wind_direction_cn(deg):
    dirs = ["北", "东北偏北", "东北", "东北偏东", "东", "东南偏东", "东南",
            "东南偏南", "南", "西南偏南", "西南", "西南偏西", "西", "西北偏西",
            "西北", "西北偏北"]
    idx = round((deg % 360) / 22.5) % 16
    return dirs[idx]


def skycon_cn(code):
    return SKYCON_CN.get(code, code)


# --------------------------------------------------------------------------
# 底层请求
# --------------------------------------------------------------------------

def _get(path, params=None):
    url = BASE + path
    if params:
        url += "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, timeout=20) as resp:
        data = json.loads(resp.read().decode("utf-8"))
    if data.get("status") != "ok":
        raise RuntimeError("API 返回异常: " + json.dumps(data, ensure_ascii=False))
    return data


def _loc(lon, lat):
    """app 坐标格式：经度在前、纬度在后"""
    return f"{lon},{lat}"


# --------------------------------------------------------------------------
# 业务接口（对应 com.nowcasting.repo.A 的实时/分钟降水/天气卡）
# --------------------------------------------------------------------------

def get_realtime(lon, lat, lang="zh_CN"):
    """天气实况（接口 A.l / A.j）：温度、湿度、天气现象、风、气压、空气质量、生活指数、当前降水强度。"""
    path = f"/v2.7/{TOKEN}/{_loc(lon, lat)}/realtime"
    return _get(path, {"lang": lang})


def get_minutely(lon, lat, lang="zh_CN"):
    """分钟级降水预报（接口 A.f）：未来两小时逐分钟降水强度 + 降水概率 + 自然语言描述。"""
    path = f"/v2.7/{TOKEN}/{_loc(lon, lat)}/minutely"
    return _get(path, {"lang": lang})


def get_weather_card(lon, lat, hourlysteps=48, lang="zh_CN"):
    """天气卡（接口 A.e）：合并 minutely + hourly + alert(预警) + forecast_keypoint(总结)。"""
    path = f"/v2.7/{TOKEN}/{_loc(lon, lat)}/weather"
    params = {
        "granu": "minutely,hourly",
        "alert": "true",
        "fields": "skycon,precipitation,alert,radar,wind,tmp",
        "unit": "metric:v2",
        "hourlysteps": hourlysteps,
        "lang": lang,
    }
    return _get(path, params)


# --------------------------------------------------------------------------
# 结果解析（把原始 JSON 转成中文可读结构）
# --------------------------------------------------------------------------

def parse_realtime(data):
    rt = data["result"]["realtime"]
    w = rt.get("wind", {})
    aq = rt.get("air_quality", {})
    li = rt.get("life_index", {})
    return {
        "天气现象": skycon_cn(rt.get("skycon")),
        "温度(℃)": rt.get("temperature"),
        "体感温度(℃)": rt.get("apparent_temperature"),
        "湿度(%)": round((rt.get("humidity") or 0) * 100),
        "云量": rt.get("cloudrate"),
        "风向": wind_direction_cn(w.get("direction", 0)),
        "风速(m/s)": w.get("speed"),
        "气压(Pa)": rt.get("pressure"),
        "能见度(km)": rt.get("visibility"),
        "空气质量": {
            "AQI(中国)": (aq.get("aqi") or {}).get("chn"),
            "AQI(美国)": (aq.get("aqi") or {}).get("usa"),
            "等级": (aq.get("description") or {}).get("chn"),
            "PM2.5": aq.get("pm25"),
        },
        "生活指数": {
            "紫外线": f"{(li.get('ultraviolet') or {}).get('index')} "
                      f"{(li.get('ultraviolet') or {}).get('desc')}",
            "舒适度": f"{(li.get('comfort') or {}).get('index')} "
                      f"{(li.get('comfort') or {}).get('desc')}",
        },
        "当前降水": {
            "强度": (rt.get("precipitation", {}).get("local", {}).get("intensity")),
            "数据源": (rt.get("precipitation", {}).get("local", {}).get("datasource")),
            "最近降水距离(m)": (rt.get("precipitation", {}).get("nearest", {}).get("distance")),
        },
    }


def parse_minutely(data):
    m = data["result"]["minutely"]
    prob = m.get("probability") or []
    precip = m.get("precipitation") or []
    # 降水概率数组每个元素对应一个时间窗（分钟级时通常为若干档）
    max_prob = max(prob) if prob else 0
    max_precip = max(precip) if precip else 0
    return {
        "描述": m.get("description"),
        "数据源": m.get("datasource"),
        "降水概率(各档)": prob,
        "最大降水概率": round(max_prob, 3),
        "最大降水强度": max_precip,
        "逐分钟降水强度点数": len(precip),
    }


def parse_card(data):
    res = data["result"]
    out = {"总结(forecast_keypoint)": res.get("forecast_keypoint")}
    if "minutely" in res:
        out["分钟级降水"] = parse_minutely({"result": res})
    if "alert" in res:
        alerts = res["alert"].get("content") or []
        out["预警"] = [
            {"标题": a.get("title"), "描述": a.get("description"),
             "等级": a.get("severity"), "类型": a.get("type")}
            for a in alerts
        ] if alerts else "无"
    if "hourly" in res:
        hp = [(h.get("datetime"), h.get("value"), h.get("probability"))
              for h in (res["hourly"].get("precipitation") or [])]
        out["逐小时降水(前6段)"] = hp[:6]
    return out


# --------------------------------------------------------------------------
# 便捷聚合：一次拿全「天气情况 + 降水概率」
# --------------------------------------------------------------------------

def get_weather(lon, lat, lang="zh_CN"):
    """返回 {realtime, minutely} 两份解析后的中文结构。"""
    return {
        "realtime": parse_realtime(get_realtime(lon, lat, lang)),
        "minutely": parse_minutely(get_minutely(lon, lat, lang)),
    }


if __name__ == "__main__":
    # 默认北京天安门坐标
    lon, lat = 116.397, 39.908
    print("=== 天气实况 ===")
    print(json.dumps(parse_realtime(get_realtime(lon, lat)), ensure_ascii=False, indent=2))
    print("\n=== 分钟级降水概率 ===")
    print(json.dumps(parse_minutely(get_minutely(lon, lat)), ensure_ascii=False, indent=2))
