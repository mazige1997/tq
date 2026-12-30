use jni::objects::{JClass, JString};
use jni::sys::jstring;
use jni::JNIEnv;

#[no_mangle]
pub extern "system" fn Java_cn_caiyun_weather_WeatherBridge_nativeDescribeSkycon(
    mut env: JNIEnv,
    _class: JClass,
    code: JString,
) -> jstring {
    let value: String = match env.get_string(&code) {
        Ok(value) => value.into(),
        Err(_) => String::new(),
    };
    let description = match value.as_str() {
        "CLEAR_DAY" => "晴",
        "CLEAR_NIGHT" => "晴",
        "PARTLY_CLOUDY_DAY" | "PARTLY_CLOUDY_NIGHT" => "多云",
        "CLOUDY" => "阴",
        "LIGHT_HAZE" => "轻度雾霾",
        "MODERATE_HAZE" => "中度雾霾",
        "HEAVY_HAZE" => "重度雾霾",
        "LIGHT_RAIN" => "小雨",
        "MODERATE_RAIN" => "中雨",
        "HEAVY_RAIN" => "大雨",
        "STORM_RAIN" => "暴雨",
        "FOG" => "雾",
        "LIGHT_SNOW" => "小雪",
        "MODERATE_SNOW" => "中雪",
        "HEAVY_SNOW" => "大雪",
        "STORM_SNOW" => "暴雪",
        "DUST" => "浮尘",
        "SAND" => "沙尘",
        "WIND" => "大风",
        _ => value.as_str(),
    };
    env.new_string(description).map(|result| result.into_raw()).unwrap_or(std::ptr::null_mut())
}
