# JNI：保留 WeatherBridge 及其 native 方法名，使 Rust 库导出的符号能正确匹配
-keepclasseswithmembernames class * {
    native <methods>;
}
-keep class cn.caiyun.weather.WeatherBridge { *; }
