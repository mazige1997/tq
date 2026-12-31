package cn.caiyun.weather

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.DefaultFillType
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * 仅保留应用实际用到的图标，替代体积庞大的 material-icons-extended 全量图标库。
 * 路径数据来自 AndroidX material-icons（Apache-2.0）。
 */
internal object WeatherIcons {
    val Add: ImageVector by lazy {
        weatherIcon(name = "Filled.Add") {
        weatherPath {
        moveTo(19.0f, 13.0f)
        horizontalLineToRelative(-6.0f)
        verticalLineToRelative(6.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(-6.0f)
        horizontalLineTo(5.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(6.0f)
        verticalLineTo(5.0f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(6.0f)
        horizontalLineToRelative(6.0f)
        verticalLineToRelative(2.0f)
        close()
        }
        }
    }

    val ArrowDropDown: ImageVector by lazy {
        weatherIcon(name = "Filled.ArrowDropDown") {
        weatherPath {
        moveTo(7.0f, 10.0f)
        lineToRelative(5.0f, 5.0f)
        lineToRelative(5.0f, -5.0f)
        close()
        }
        }
    }

    val LocationOn: ImageVector by lazy {
        weatherIcon(name = "Filled.LocationOn") {
        weatherPath {
        moveTo(12.0f, 2.0f)
        curveTo(8.13f, 2.0f, 5.0f, 5.13f, 5.0f, 9.0f)
        curveToRelative(0.0f, 5.25f, 7.0f, 13.0f, 7.0f, 13.0f)
        reflectiveCurveToRelative(7.0f, -7.75f, 7.0f, -13.0f)
        curveToRelative(0.0f, -3.87f, -3.13f, -7.0f, -7.0f, -7.0f)
        close()
        moveTo(12.0f, 11.5f)
        curveToRelative(-1.38f, 0.0f, -2.5f, -1.12f, -2.5f, -2.5f)
        reflectiveCurveToRelative(1.12f, -2.5f, 2.5f, -2.5f)
        reflectiveCurveToRelative(2.5f, 1.12f, 2.5f, 2.5f)
        reflectiveCurveToRelative(-1.12f, 2.5f, -2.5f, 2.5f)
        close()
        }
        }
    }

    val MyLocation: ImageVector by lazy {
        weatherIcon(name = "Filled.MyLocation") {
        weatherPath {
        moveTo(12.0f, 8.0f)
        curveToRelative(-2.21f, 0.0f, -4.0f, 1.79f, -4.0f, 4.0f)
        reflectiveCurveToRelative(1.79f, 4.0f, 4.0f, 4.0f)
        reflectiveCurveToRelative(4.0f, -1.79f, 4.0f, -4.0f)
        reflectiveCurveToRelative(-1.79f, -4.0f, -4.0f, -4.0f)
        close()
        moveTo(20.94f, 11.0f)
        curveToRelative(-0.46f, -4.17f, -3.77f, -7.48f, -7.94f, -7.94f)
        lineTo(13.0f, 1.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(2.06f)
        curveTo(6.83f, 3.52f, 3.52f, 6.83f, 3.06f, 11.0f)
        lineTo(1.0f, 11.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(2.06f)
        curveToRelative(0.46f, 4.17f, 3.77f, 7.48f, 7.94f, 7.94f)
        lineTo(11.0f, 23.0f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(-2.06f)
        curveToRelative(4.17f, -0.46f, 7.48f, -3.77f, 7.94f, -7.94f)
        lineTo(23.0f, 13.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(-2.06f)
        close()
        moveTo(12.0f, 19.0f)
        curveToRelative(-3.87f, 0.0f, -7.0f, -3.13f, -7.0f, -7.0f)
        reflectiveCurveToRelative(3.13f, -7.0f, 7.0f, -7.0f)
        reflectiveCurveToRelative(7.0f, 3.13f, 7.0f, 7.0f)
        reflectiveCurveToRelative(-3.13f, 7.0f, -7.0f, 7.0f)
        close()
        }
        }
    }

    val Refresh: ImageVector by lazy {
        weatherIcon(name = "Filled.Refresh") {
        weatherPath {
        moveTo(17.65f, 6.35f)
        curveTo(16.2f, 4.9f, 14.21f, 4.0f, 12.0f, 4.0f)
        curveToRelative(-4.42f, 0.0f, -7.99f, 3.58f, -7.99f, 8.0f)
        reflectiveCurveToRelative(3.57f, 8.0f, 7.99f, 8.0f)
        curveToRelative(3.73f, 0.0f, 6.84f, -2.55f, 7.73f, -6.0f)
        horizontalLineToRelative(-2.08f)
        curveToRelative(-0.82f, 2.33f, -3.04f, 4.0f, -5.65f, 4.0f)
        curveToRelative(-3.31f, 0.0f, -6.0f, -2.69f, -6.0f, -6.0f)
        reflectiveCurveToRelative(2.69f, -6.0f, 6.0f, -6.0f)
        curveToRelative(1.66f, 0.0f, 3.14f, 0.69f, 4.22f, 1.78f)
        lineTo(13.0f, 11.0f)
        horizontalLineToRelative(7.0f)
        verticalLineTo(4.0f)
        lineToRelative(-2.35f, 2.35f)
        close()
        }
        }
    }

    val Search: ImageVector by lazy {
        weatherIcon(name = "Filled.Search") {
        weatherPath {
        moveTo(15.5f, 14.0f)
        horizontalLineToRelative(-0.79f)
        lineToRelative(-0.28f, -0.27f)
        curveTo(15.41f, 12.59f, 16.0f, 11.11f, 16.0f, 9.5f)
        curveTo(16.0f, 5.91f, 13.09f, 3.0f, 9.5f, 3.0f)
        reflectiveCurveTo(3.0f, 5.91f, 3.0f, 9.5f)
        reflectiveCurveTo(5.91f, 16.0f, 9.5f, 16.0f)
        curveToRelative(1.61f, 0.0f, 3.09f, -0.59f, 4.23f, -1.57f)
        lineToRelative(0.27f, 0.28f)
        verticalLineToRelative(0.79f)
        lineToRelative(5.0f, 4.99f)
        lineTo(20.49f, 19.0f)
        lineToRelative(-4.99f, -5.0f)
        close()
        moveTo(9.5f, 14.0f)
        curveTo(7.01f, 14.0f, 5.0f, 11.99f, 5.0f, 9.5f)
        reflectiveCurveTo(7.01f, 5.0f, 9.5f, 5.0f)
        reflectiveCurveTo(14.0f, 7.01f, 14.0f, 9.5f)
        reflectiveCurveTo(11.99f, 14.0f, 9.5f, 14.0f)
        close()
        }
        }
    }

    val Clear: ImageVector by lazy {
        weatherIcon(name = "Filled.Clear") {
        weatherPath {
        moveTo(19.0f, 6.41f)
        lineTo(17.59f, 5.0f)
        lineTo(12.0f, 10.59f)
        lineTo(6.41f, 5.0f)
        lineTo(5.0f, 6.41f)
        lineTo(10.59f, 12.0f)
        lineTo(5.0f, 17.59f)
        lineTo(6.41f, 19.0f)
        lineTo(12.0f, 13.41f)
        lineTo(17.59f, 19.0f)
        lineTo(19.0f, 17.59f)
        lineTo(13.41f, 12.0f)
        close()
        }
        }
    }

    val Warning: ImageVector by lazy {
        weatherIcon(name = "Filled.Warning") {
        weatherPath {
        moveTo(1.0f, 21.0f)
        horizontalLineToRelative(22.0f)
        lineTo(12.0f, 2.0f)
        lineTo(1.0f, 21.0f)
        close()
        moveTo(13.0f, 18.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(2.0f)
        close()
        moveTo(13.0f, 14.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(-4.0f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(4.0f)
        close()
        }
        }
    }

    val WaterDrop: ImageVector by lazy {
        weatherIcon(name = "Filled.WaterDrop") {
        weatherPath {
        moveTo(12.0f, 2.0f)
        curveToRelative(-5.33f, 4.55f, -8.0f, 8.48f, -8.0f, 11.8f)
        curveToRelative(0.0f, 4.98f, 3.8f, 8.2f, 8.0f, 8.2f)
        reflectiveCurveToRelative(8.0f, -3.22f, 8.0f, -8.2f)
        curveTo(20.0f, 10.48f, 17.33f, 6.55f, 12.0f, 2.0f)
        close()
        moveTo(7.83f, 14.0f)
        curveToRelative(0.37f, 0.0f, 0.67f, 0.26f, 0.74f, 0.62f)
        curveToRelative(0.41f, 2.22f, 2.28f, 2.98f, 3.64f, 2.87f)
        curveToRelative(0.43f, -0.02f, 0.79f, 0.32f, 0.79f, 0.75f)
        curveToRelative(0.0f, 0.4f, -0.32f, 0.73f, -0.72f, 0.75f)
        curveToRelative(-2.13f, 0.13f, -4.62f, -1.09f, -5.19f, -4.12f)
        curveTo(7.01f, 14.42f, 7.37f, 14.0f, 7.83f, 14.0f)
        close()
        }
        }
    }

    val WbSunny: ImageVector by lazy {
        weatherIcon(name = "Filled.WbSunny") {
        weatherPath {
        moveTo(6.76f, 4.84f)
        lineToRelative(-1.8f, -1.79f)
        lineToRelative(-1.41f, 1.41f)
        lineToRelative(1.79f, 1.79f)
        lineToRelative(1.42f, -1.41f)
        close()
        moveTo(4.0f, 10.5f)
        lineTo(1.0f, 10.5f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(3.0f)
        verticalLineToRelative(-2.0f)
        close()
        moveTo(13.0f, 0.55f)
        horizontalLineToRelative(-2.0f)
        lineTo(11.0f, 3.5f)
        horizontalLineToRelative(2.0f)
        lineTo(13.0f, 0.55f)
        close()
        moveTo(20.45f, 4.46f)
        lineToRelative(-1.41f, -1.41f)
        lineToRelative(-1.79f, 1.79f)
        lineToRelative(1.41f, 1.41f)
        lineToRelative(1.79f, -1.79f)
        close()
        moveTo(17.24f, 18.16f)
        lineToRelative(1.79f, 1.8f)
        lineToRelative(1.41f, -1.41f)
        lineToRelative(-1.8f, -1.79f)
        lineToRelative(-1.4f, 1.4f)
        close()
        moveTo(20.0f, 10.5f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(3.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(-3.0f)
        close()
        moveTo(12.0f, 5.5f)
        curveToRelative(-3.31f, 0.0f, -6.0f, 2.69f, -6.0f, 6.0f)
        reflectiveCurveToRelative(2.69f, 6.0f, 6.0f, 6.0f)
        reflectiveCurveToRelative(6.0f, -2.69f, 6.0f, -6.0f)
        reflectiveCurveToRelative(-2.69f, -6.0f, -6.0f, -6.0f)
        close()
        moveTo(11.0f, 22.45f)
        horizontalLineToRelative(2.0f)
        lineTo(13.0f, 19.5f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(2.95f)
        close()
        moveTo(3.55f, 18.54f)
        lineToRelative(1.41f, 1.41f)
        lineToRelative(1.79f, -1.8f)
        lineToRelative(-1.41f, -1.41f)
        lineToRelative(-1.79f, 1.8f)
        close()
        }
        }
    }

    val AcUnit: ImageVector by lazy {
        weatherIcon(name = "Filled.AcUnit") {
        weatherPath {
        moveTo(22.0f, 11.0f)
        horizontalLineToRelative(-4.17f)
        lineToRelative(3.24f, -3.24f)
        lineToRelative(-1.41f, -1.42f)
        lineTo(15.0f, 11.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineTo(9.0f)
        lineToRelative(4.66f, -4.66f)
        lineToRelative(-1.42f, -1.41f)
        lineTo(13.0f, 6.17f)
        verticalLineTo(2.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(4.17f)
        lineTo(7.76f, 2.93f)
        lineTo(6.34f, 4.34f)
        lineTo(11.0f, 9.0f)
        verticalLineToRelative(2.0f)
        horizontalLineTo(9.0f)
        lineTo(4.34f, 6.34f)
        lineTo(2.93f, 7.76f)
        lineTo(6.17f, 11.0f)
        horizontalLineTo(2.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(4.17f)
        lineToRelative(-3.24f, 3.24f)
        lineToRelative(1.41f, 1.42f)
        lineTo(9.0f, 13.0f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(2.0f)
        lineToRelative(-4.66f, 4.66f)
        lineToRelative(1.42f, 1.41f)
        lineTo(11.0f, 17.83f)
        verticalLineTo(22.0f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(-4.17f)
        lineToRelative(3.24f, 3.24f)
        lineToRelative(1.42f, -1.41f)
        lineTo(13.0f, 15.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(2.0f)
        lineToRelative(4.66f, 4.66f)
        lineToRelative(1.41f, -1.42f)
        lineTo(17.83f, 13.0f)
        horizontalLineTo(22.0f)
        close()
        }
        }
    }

    val Air: ImageVector by lazy {
        weatherIcon(name = "Filled.Air") {
        weatherPath {
        moveTo(14.5f, 17.0f)
        curveToRelative(0.0f, 1.65f, -1.35f, 3.0f, -3.0f, 3.0f)
        reflectiveCurveToRelative(-3.0f, -1.35f, -3.0f, -3.0f)
        horizontalLineToRelative(2.0f)
        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        horizontalLineTo(2.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(9.5f)
        curveTo(13.15f, 14.0f, 14.5f, 15.35f, 14.5f, 17.0f)
        close()
        moveTo(19.0f, 6.5f)
        curveTo(19.0f, 4.57f, 17.43f, 3.0f, 15.5f, 3.0f)
        reflectiveCurveTo(12.0f, 4.57f, 12.0f, 6.5f)
        horizontalLineToRelative(2.0f)
        curveTo(14.0f, 5.67f, 14.67f, 5.0f, 15.5f, 5.0f)
        reflectiveCurveTo(17.0f, 5.67f, 17.0f, 6.5f)
        reflectiveCurveTo(16.33f, 8.0f, 15.5f, 8.0f)
        horizontalLineTo(2.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(13.5f)
        curveTo(17.43f, 10.0f, 19.0f, 8.43f, 19.0f, 6.5f)
        close()
        moveTo(18.5f, 11.0f)
        horizontalLineTo(2.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(16.5f)
        curveToRelative(0.83f, 0.0f, 1.5f, 0.67f, 1.5f, 1.5f)
        reflectiveCurveTo(19.33f, 16.0f, 18.5f, 16.0f)
        verticalLineToRelative(2.0f)
        curveToRelative(1.93f, 0.0f, 3.5f, -1.57f, 3.5f, -3.5f)
        reflectiveCurveTo(20.43f, 11.0f, 18.5f, 11.0f)
        close()
        }
        }
    }

    val BlurOn: ImageVector by lazy {
        weatherIcon(name = "Filled.BlurOn") {
        weatherPath {
        moveTo(6.0f, 13.0f)
        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        close()
        moveTo(6.0f, 17.0f)
        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        close()
        moveTo(6.0f, 9.0f)
        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        close()
        moveTo(3.0f, 9.5f)
        curveToRelative(-0.28f, 0.0f, -0.5f, 0.22f, -0.5f, 0.5f)
        reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
        reflectiveCurveToRelative(0.5f, -0.22f, 0.5f, -0.5f)
        reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
        close()
        moveTo(6.0f, 5.0f)
        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        close()
        moveTo(21.0f, 10.5f)
        curveToRelative(0.28f, 0.0f, 0.5f, -0.22f, 0.5f, -0.5f)
        reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
        reflectiveCurveToRelative(-0.5f, 0.22f, -0.5f, 0.5f)
        reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
        close()
        moveTo(14.0f, 7.0f)
        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        close()
        moveTo(14.0f, 3.5f)
        curveToRelative(0.28f, 0.0f, 0.5f, -0.22f, 0.5f, -0.5f)
        reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
        reflectiveCurveToRelative(-0.5f, 0.22f, -0.5f, 0.5f)
        reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
        close()
        moveTo(3.0f, 13.5f)
        curveToRelative(-0.28f, 0.0f, -0.5f, 0.22f, -0.5f, 0.5f)
        reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
        reflectiveCurveToRelative(0.5f, -0.22f, 0.5f, -0.5f)
        reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
        close()
        moveTo(10.0f, 20.5f)
        curveToRelative(-0.28f, 0.0f, -0.5f, 0.22f, -0.5f, 0.5f)
        reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
        reflectiveCurveToRelative(0.5f, -0.22f, 0.5f, -0.5f)
        reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
        close()
        moveTo(10.0f, 3.5f)
        curveToRelative(0.28f, 0.0f, 0.5f, -0.22f, 0.5f, -0.5f)
        reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
        reflectiveCurveToRelative(-0.5f, 0.22f, -0.5f, 0.5f)
        reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
        close()
        moveTo(10.0f, 7.0f)
        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        close()
        moveTo(10.0f, 12.5f)
        curveToRelative(-0.83f, 0.0f, -1.5f, 0.67f, -1.5f, 1.5f)
        reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f)
        reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
        reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
        close()
        moveTo(18.0f, 13.0f)
        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        close()
        moveTo(18.0f, 17.0f)
        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        close()
        moveTo(18.0f, 9.0f)
        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        close()
        moveTo(18.0f, 5.0f)
        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        close()
        moveTo(21.0f, 13.5f)
        curveToRelative(-0.28f, 0.0f, -0.5f, 0.22f, -0.5f, 0.5f)
        reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
        reflectiveCurveToRelative(0.5f, -0.22f, 0.5f, -0.5f)
        reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
        close()
        moveTo(14.0f, 17.0f)
        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        close()
        moveTo(14.0f, 20.5f)
        curveToRelative(-0.28f, 0.0f, -0.5f, 0.22f, -0.5f, 0.5f)
        reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
        reflectiveCurveToRelative(0.5f, -0.22f, 0.5f, -0.5f)
        reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
        close()
        moveTo(10.0f, 8.5f)
        curveToRelative(-0.83f, 0.0f, -1.5f, 0.67f, -1.5f, 1.5f)
        reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f)
        reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
        reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
        close()
        moveTo(10.0f, 17.0f)
        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
        close()
        moveTo(14.0f, 12.5f)
        curveToRelative(-0.83f, 0.0f, -1.5f, 0.67f, -1.5f, 1.5f)
        reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f)
        reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
        reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
        close()
        moveTo(14.0f, 8.5f)
        curveToRelative(-0.83f, 0.0f, -1.5f, 0.67f, -1.5f, 1.5f)
        reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f)
        reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
        reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
        close()
        }
        }
    }

    val Cloud: ImageVector by lazy {
        weatherIcon(name = "Filled.Cloud") {
        weatherPath {
        moveTo(19.35f, 10.04f)
        curveTo(18.67f, 6.59f, 15.64f, 4.0f, 12.0f, 4.0f)
        curveTo(9.11f, 4.0f, 6.6f, 5.64f, 5.35f, 8.04f)
        curveTo(2.34f, 8.36f, 0.0f, 10.91f, 0.0f, 14.0f)
        curveToRelative(0.0f, 3.31f, 2.69f, 6.0f, 6.0f, 6.0f)
        horizontalLineToRelative(13.0f)
        curveToRelative(2.76f, 0.0f, 5.0f, -2.24f, 5.0f, -5.0f)
        curveToRelative(0.0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
        close()
        }
        }
    }

    val FlashOn: ImageVector by lazy {
        weatherIcon(name = "Filled.FlashOn") {
        weatherPath {
        moveTo(7.0f, 2.0f)
        verticalLineToRelative(11.0f)
        horizontalLineToRelative(3.0f)
        verticalLineToRelative(9.0f)
        lineToRelative(7.0f, -12.0f)
        horizontalLineToRelative(-4.0f)
        lineToRelative(4.0f, -8.0f)
        close()
        }
        }
    }

    val CheckCircle: ImageVector by lazy {
        weatherIcon(name = "Filled.CheckCircle") {
        weatherPath {
        moveTo(12.0f, 2.0f)
        curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
        reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
        reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
        reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
        close()
        moveTo(10.0f, 17.0f)
        lineToRelative(-5.0f, -5.0f)
        lineToRelative(1.41f, -1.41f)
        lineTo(10.0f, 14.17f)
        lineToRelative(7.59f, -7.59f)
        lineTo(19.0f, 8.0f)
        lineToRelative(-9.0f, 9.0f)
        close()
        }
        }
    }

    val Info: ImageVector by lazy {
        weatherIcon(name = "Filled.Info") {
        weatherPath {
        moveTo(12.0f, 2.0f)
        curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
        reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
        reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
        reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
        close()
        moveTo(13.0f, 17.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(-6.0f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(6.0f)
        close()
        moveTo(13.0f, 9.0f)
        horizontalLineToRelative(-2.0f)
        lineTo(11.0f, 7.0f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(2.0f)
        close()
        }
        }
    }

    val Thermostat: ImageVector by lazy {
        weatherIcon(name = "Filled.Thermostat") {
        weatherPath {
        moveTo(15.0f, 13.0f)
        verticalLineTo(5.0f)
        curveToRelative(0.0f, -1.66f, -1.34f, -3.0f, -3.0f, -3.0f)
        reflectiveCurveTo(9.0f, 3.34f, 9.0f, 5.0f)
        verticalLineToRelative(8.0f)
        curveToRelative(-1.21f, 0.91f, -2.0f, 2.37f, -2.0f, 4.0f)
        curveToRelative(0.0f, 2.76f, 2.24f, 5.0f, 5.0f, 5.0f)
        reflectiveCurveToRelative(5.0f, -2.24f, 5.0f, -5.0f)
        curveTo(17.0f, 15.37f, 16.21f, 13.91f, 15.0f, 13.0f)
        close()
        moveTo(11.0f, 11.0f)
        verticalLineTo(5.0f)
        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
        verticalLineToRelative(1.0f)
        horizontalLineToRelative(-1.0f)
        verticalLineToRelative(1.0f)
        horizontalLineToRelative(1.0f)
        verticalLineToRelative(1.0f)
        verticalLineToRelative(1.0f)
        horizontalLineToRelative(-1.0f)
        verticalLineToRelative(1.0f)
        horizontalLineToRelative(1.0f)
        verticalLineToRelative(1.0f)
        horizontalLineTo(11.0f)
        close()
        }
        }
    }

    val Eco: ImageVector by lazy {
        weatherIcon(name = "Filled.Eco") {
        weatherPath {
        moveTo(6.05f, 8.05f)
        curveToRelative(-2.73f, 2.73f, -2.73f, 7.15f, -0.02f, 9.88f)
        curveToRelative(1.47f, -3.4f, 4.09f, -6.24f, 7.36f, -7.93f)
        curveToRelative(-2.77f, 2.34f, -4.71f, 5.61f, -5.39f, 9.32f)
        curveToRelative(2.6f, 1.23f, 5.8f, 0.78f, 7.95f, -1.37f)
        curveTo(19.43f, 14.47f, 20.0f, 4.0f, 20.0f, 4.0f)
        reflectiveCurveTo(9.53f, 4.57f, 6.05f, 8.05f)
        close()
        }
        }
    }

    val Checkroom: ImageVector by lazy {
        weatherIcon(name = "Filled.Checkroom") {
        weatherPath {
        moveTo(21.6f, 18.2f)
        lineTo(13.0f, 11.75f)
        verticalLineToRelative(-0.91f)
        curveToRelative(1.65f, -0.49f, 2.8f, -2.17f, 2.43f, -4.05f)
        curveToRelative(-0.26f, -1.31f, -1.3f, -2.4f, -2.61f, -2.7f)
        curveTo(10.54f, 3.57f, 8.5f, 5.3f, 8.5f, 7.5f)
        horizontalLineToRelative(2.0f)
        curveTo(10.5f, 6.67f, 11.17f, 6.0f, 12.0f, 6.0f)
        reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
        curveToRelative(0.0f, 0.84f, -0.69f, 1.52f, -1.53f, 1.5f)
        curveTo(11.43f, 8.99f, 11.0f, 9.45f, 11.0f, 9.99f)
        verticalLineToRelative(1.76f)
        lineTo(2.4f, 18.2f)
        curveTo(1.63f, 18.78f, 2.04f, 20.0f, 3.0f, 20.0f)
        horizontalLineToRelative(9.0f)
        horizontalLineToRelative(9.0f)
        curveTo(21.96f, 20.0f, 22.37f, 18.78f, 21.6f, 18.2f)
        close()
        moveTo(6.0f, 18.0f)
        lineToRelative(6.0f, -4.5f)
        lineToRelative(6.0f, 4.5f)
        horizontalLineTo(6.0f)
        close()
        }
        }
    }

    val DirectionsRun: ImageVector by lazy {
        weatherIcon(name = "Filled.DirectionsRun") {
        weatherPath {
        moveTo(13.49f, 5.48f)
        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
        reflectiveCurveToRelative(-0.9f, -2.0f, -2.0f, -2.0f)
        reflectiveCurveToRelative(-2.0f, 0.9f, -2.0f, 2.0f)
        reflectiveCurveToRelative(0.9f, 2.0f, 2.0f, 2.0f)
        close()
        moveTo(9.89f, 19.38f)
        lineToRelative(1.0f, -4.4f)
        lineToRelative(2.1f, 2.0f)
        verticalLineToRelative(6.0f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(-7.5f)
        lineToRelative(-2.1f, -2.0f)
        lineToRelative(0.6f, -3.0f)
        curveToRelative(1.3f, 1.5f, 3.3f, 2.5f, 5.5f, 2.5f)
        verticalLineToRelative(-2.0f)
        curveToRelative(-1.9f, 0.0f, -3.5f, -1.0f, -4.3f, -2.4f)
        lineToRelative(-1.0f, -1.6f)
        curveToRelative(-0.4f, -0.6f, -1.0f, -1.0f, -1.7f, -1.0f)
        curveToRelative(-0.3f, 0.0f, -0.5f, 0.1f, -0.8f, 0.1f)
        lineToRelative(-5.2f, 2.2f)
        verticalLineToRelative(4.7f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(-3.4f)
        lineToRelative(1.8f, -0.7f)
        lineToRelative(-1.6f, 8.1f)
        lineToRelative(-4.9f, -1.0f)
        lineToRelative(-0.4f, 2.0f)
        lineToRelative(7.0f, 1.4f)
        close()
        }
        }
    }

    val Umbrella: ImageVector by lazy {
        weatherIcon(name = "Filled.Umbrella") {
        weatherPath {
        moveTo(14.5f, 6.92f)
        lineTo(13.0f, 5.77f)
        verticalLineTo(3.88f)
        verticalLineTo(3.4f)
        curveToRelative(0.0f, -0.26f, 0.22f, -0.48f, 0.5f, -0.48f)
        curveToRelative(0.28f, 0.0f, 0.5f, 0.21f, 0.5f, 0.48f)
        verticalLineTo(4.0f)
        horizontalLineToRelative(2.0f)
        verticalLineTo(3.4f)
        curveTo(16.0f, 2.07f, 14.88f, 1.0f, 13.5f, 1.0f)
        curveTo(12.12f, 1.0f, 11.0f, 2.07f, 11.0f, 3.4f)
        verticalLineToRelative(0.48f)
        verticalLineToRelative(1.89f)
        lineTo(9.5f, 6.92f)
        lineTo(6.0f, 6.07f)
        lineToRelative(5.05f, 15.25f)
        curveTo(11.2f, 21.77f, 11.6f, 22.0f, 12.0f, 22.0f)
        reflectiveCurveToRelative(0.8f, -0.23f, 0.95f, -0.69f)
        lineTo(18.0f, 6.07f)
        lineTo(14.5f, 6.92f)
        close()
        moveTo(13.28f, 8.5f)
        lineToRelative(0.76f, 0.58f)
        lineToRelative(0.92f, -0.23f)
        lineTo(13.0f, 14.8f)
        verticalLineTo(8.29f)
        lineTo(13.28f, 8.5f)
        close()
        moveTo(9.96f, 9.09f)
        lineToRelative(0.76f, -0.58f)
        lineTo(11.0f, 8.29f)
        verticalLineToRelative(6.51f)
        lineTo(9.03f, 8.86f)
        lineTo(9.96f, 9.09f)
        close()
        }
        }
    }

    val SentimentSatisfied: ImageVector by lazy {
        weatherIcon(name = "Filled.SentimentSatisfied") {
        weatherPath {
        moveTo(15.5f, 9.5f)
        moveToRelative(-1.5f, 0.0f)
        arcToRelative(1.5f, 1.5f, 0.0f, true, true, 3.0f, 0.0f)
        arcToRelative(1.5f, 1.5f, 0.0f, true, true, -3.0f, 0.0f)
        }
        weatherPath {
        moveTo(8.5f, 9.5f)
        moveToRelative(-1.5f, 0.0f)
        arcToRelative(1.5f, 1.5f, 0.0f, true, true, 3.0f, 0.0f)
        arcToRelative(1.5f, 1.5f, 0.0f, true, true, -3.0f, 0.0f)
        }
        weatherPath {
        moveTo(11.99f, 2.0f)
        curveTo(6.47f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
        reflectiveCurveToRelative(4.47f, 10.0f, 9.99f, 10.0f)
        curveTo(17.52f, 22.0f, 22.0f, 17.52f, 22.0f, 12.0f)
        reflectiveCurveTo(17.52f, 2.0f, 11.99f, 2.0f)
        close()
        moveTo(12.0f, 20.0f)
        curveToRelative(-4.42f, 0.0f, -8.0f, -3.58f, -8.0f, -8.0f)
        reflectiveCurveToRelative(3.58f, -8.0f, 8.0f, -8.0f)
        reflectiveCurveToRelative(8.0f, 3.58f, 8.0f, 8.0f)
        reflectiveCurveToRelative(-3.58f, 8.0f, -8.0f, 8.0f)
        close()
        moveTo(12.0f, 16.0f)
        curveToRelative(-0.73f, 0.0f, -1.38f, -0.18f, -1.96f, -0.52f)
        curveToRelative(-0.12f, 0.14f, -0.86f, 0.98f, -1.01f, 1.15f)
        curveToRelative(0.86f, 0.55f, 1.87f, 0.87f, 2.97f, 0.87f)
        curveToRelative(1.11f, 0.0f, 2.12f, -0.33f, 2.98f, -0.88f)
        curveToRelative(-0.97f, -1.09f, -0.01f, -0.02f, -1.01f, -1.15f)
        curveToRelative(-0.59f, 0.35f, -1.24f, 0.53f, -1.97f, 0.53f)
        close()
        }
        }
    }

    val Masks: ImageVector by lazy {
        weatherIcon(name = "Filled.Masks") {
        weatherPath {
        moveTo(19.5f, 6.0f)
        curveToRelative(-1.31f, 0.0f, -2.37f, 1.01f, -2.48f, 2.3f)
        curveTo(15.14f, 7.8f, 14.18f, 6.5f, 12.0f, 6.5f)
        curveToRelative(-2.19f, 0.0f, -3.14f, 1.3f, -5.02f, 1.8f)
        curveTo(6.87f, 7.02f, 5.81f, 6.0f, 4.5f, 6.0f)
        curveTo(3.12f, 6.0f, 2.0f, 7.12f, 2.0f, 8.5f)
        verticalLineTo(9.0f)
        curveToRelative(0.0f, 6.0f, 3.6f, 7.81f, 6.52f, 7.98f)
        curveTo(9.53f, 17.62f, 10.72f, 18.0f, 12.0f, 18.0f)
        reflectiveCurveToRelative(2.47f, -0.38f, 3.48f, -1.02f)
        curveTo(18.4f, 16.81f, 22.0f, 15.0f, 22.0f, 9.0f)
        verticalLineTo(8.5f)
        curveTo(22.0f, 7.12f, 20.88f, 6.0f, 19.5f, 6.0f)
        close()
        moveTo(3.5f, 9.0f)
        verticalLineTo(8.5f)
        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
        verticalLineToRelative(3.0f)
        curveToRelative(0.0f, 1.28f, 0.38f, 2.47f, 1.01f, 3.48f)
        curveTo(4.99f, 14.27f, 3.5f, 12.65f, 3.5f, 9.0f)
        close()
        moveTo(20.5f, 9.0f)
        curveToRelative(0.0f, 3.65f, -1.49f, 5.27f, -3.01f, 5.98f)
        curveToRelative(0.64f, -1.01f, 1.01f, -2.2f, 1.01f, -3.48f)
        verticalLineToRelative(-3.0f)
        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
        verticalLineTo(9.0f)
        close()
        moveTo(10.69f, 10.48f)
        curveToRelative(-0.44f, 0.26f, -0.96f, 0.56f, -1.69f, 0.76f)
        verticalLineTo(10.2f)
        curveToRelative(0.48f, -0.17f, 0.84f, -0.38f, 1.18f, -0.58f)
        curveTo(10.72f, 9.3f, 11.23f, 9.0f, 12.0f, 9.0f)
        reflectiveCurveToRelative(1.27f, 0.3f, 1.8f, 0.62f)
        curveToRelative(0.34f, 0.2f, 0.71f, 0.42f, 1.2f, 0.59f)
        verticalLineToRelative(1.04f)
        curveToRelative(-0.75f, -0.21f, -1.26f, -0.51f, -1.71f, -0.78f)
        curveTo(12.83f, 10.2f, 12.49f, 10.0f, 12.0f, 10.0f)
        curveTo(11.51f, 10.0f, 11.16f, 10.2f, 10.69f, 10.48f)
        close()
        }
        }
    }

    val Speed: ImageVector by lazy {
        weatherIcon(name = "Filled.Speed") {
        weatherPath {
        moveTo(20.38f, 8.57f)
        lineToRelative(-1.23f, 1.85f)
        arcToRelative(8.0f, 8.0f, 0.0f, false, true, -0.22f, 7.58f)
        lineTo(5.07f, 18.0f)
        arcTo(8.0f, 8.0f, 0.0f, false, true, 15.58f, 6.85f)
        lineToRelative(1.85f, -1.23f)
        arcTo(10.0f, 10.0f, 0.0f, false, false, 3.35f, 19.0f)
        arcToRelative(2.0f, 2.0f, 0.0f, false, false, 1.72f, 1.0f)
        horizontalLineToRelative(13.85f)
        arcToRelative(2.0f, 2.0f, 0.0f, false, false, 1.74f, -1.0f)
        arcToRelative(10.0f, 10.0f, 0.0f, false, false, -0.27f, -10.44f)
        close()
        moveTo(10.59f, 15.41f)
        arcToRelative(2.0f, 2.0f, 0.0f, false, false, 2.83f, 0.0f)
        lineToRelative(5.66f, -8.49f)
        lineToRelative(-8.49f, 5.66f)
        arcToRelative(2.0f, 2.0f, 0.0f, false, false, 0.0f, 2.83f)
        close()
        }
        }
    }

    val Visibility: ImageVector by lazy {
        weatherIcon(name = "Filled.Visibility") {
        weatherPath {
        moveTo(12.0f, 4.5f)
        curveTo(7.0f, 4.5f, 2.73f, 7.61f, 1.0f, 12.0f)
        curveToRelative(1.73f, 4.39f, 6.0f, 7.5f, 11.0f, 7.5f)
        reflectiveCurveToRelative(9.27f, -3.11f, 11.0f, -7.5f)
        curveToRelative(-1.73f, -4.39f, -6.0f, -7.5f, -11.0f, -7.5f)
        close()
        moveTo(12.0f, 17.0f)
        curveToRelative(-2.76f, 0.0f, -5.0f, -2.24f, -5.0f, -5.0f)
        reflectiveCurveToRelative(2.24f, -5.0f, 5.0f, -5.0f)
        reflectiveCurveToRelative(5.0f, 2.24f, 5.0f, 5.0f)
        reflectiveCurveToRelative(-2.24f, 5.0f, -5.0f, 5.0f)
        close()
        moveTo(12.0f, 9.0f)
        curveToRelative(-1.66f, 0.0f, -3.0f, 1.34f, -3.0f, 3.0f)
        reflectiveCurveToRelative(1.34f, 3.0f, 3.0f, 3.0f)
        reflectiveCurveToRelative(3.0f, -1.34f, 3.0f, -3.0f)
        reflectiveCurveToRelative(-1.34f, -3.0f, -3.0f, -3.0f)
        close()
        }
        }
    }

    val PlayArrow: ImageVector by lazy {
        weatherIcon(name = "Filled.PlayArrow") {
        weatherPath {
        moveTo(8.0f, 5.0f)
        verticalLineToRelative(14.0f)
        lineToRelative(11.0f, -7.0f)
        close()
        }
        }
    }

    val Pause: ImageVector by lazy {
        weatherIcon(name = "Filled.Pause") {
        weatherPath {
        moveTo(6.0f, 19.0f)
        horizontalLineToRelative(4.0f)
        lineTo(10.0f, 5.0f)
        lineTo(6.0f, 5.0f)
        verticalLineToRelative(14.0f)
        close()
        moveTo(14.0f, 5.0f)
        verticalLineToRelative(14.0f)
        horizontalLineToRelative(4.0f)
        lineTo(18.0f, 5.0f)
        horizontalLineToRelative(-4.0f)
        close()
        }
        }
    }

    val NearMe: ImageVector by lazy {
        weatherIcon(name = "Filled.NearMe") {
        weatherPath {
        moveTo(21.0f, 3.0f)
        lineTo(3.0f, 10.53f)
        verticalLineToRelative(0.98f)
        lineToRelative(6.84f, 2.65f)
        lineTo(12.48f, 21.0f)
        horizontalLineToRelative(0.98f)
        lineTo(21.0f, 3.0f)
        close()
        }
        }
    }

    val Public: ImageVector by lazy {
        weatherIcon(name = "Filled.Public") {
        weatherPath {
        moveTo(12.0f, 2.0f)
        curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
        reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
        reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
        reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
        close()
        moveTo(11.0f, 19.93f)
        curveToRelative(-3.95f, -0.49f, -7.0f, -3.85f, -7.0f, -7.93f)
        curveToRelative(0.0f, -0.62f, 0.08f, -1.21f, 0.21f, -1.79f)
        lineTo(9.0f, 15.0f)
        verticalLineToRelative(1.0f)
        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
        verticalLineToRelative(1.93f)
        close()
        moveTo(17.9f, 17.39f)
        curveToRelative(-0.26f, -0.81f, -1.0f, -1.39f, -1.9f, -1.39f)
        horizontalLineToRelative(-1.0f)
        verticalLineToRelative(-3.0f)
        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
        lineTo(8.0f, 12.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(2.0f)
        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
        lineTo(11.0f, 7.0f)
        horizontalLineToRelative(2.0f)
        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
        verticalLineToRelative(-0.41f)
        curveToRelative(2.93f, 1.19f, 5.0f, 4.06f, 5.0f, 7.41f)
        curveToRelative(0.0f, 2.08f, -0.8f, 3.97f, -2.1f, 5.39f)
        close()
        }
        }
    }

    val ArrowBack: ImageVector by lazy {
        weatherIcon(name = "Filled.ArrowBack") {
        weatherPath {
        moveTo(20.0f, 11.0f)
        horizontalLineTo(7.83f)
        lineToRelative(5.59f, -5.59f)
        lineTo(12.0f, 4.0f)
        lineToRelative(-8.0f, 8.0f)
        lineToRelative(8.0f, 8.0f)
        lineToRelative(1.41f, -1.41f)
        lineTo(7.83f, 13.0f)
        horizontalLineTo(20.0f)
        verticalLineToRelative(-2.0f)
        close()
        }
        }
    }

    val Star: ImageVector by lazy {
        weatherIcon(name = "Filled.Star") {
        weatherPath {
        moveTo(12.0f, 17.27f)
        lineTo(18.18f, 21.0f)
        lineToRelative(-1.64f, -7.03f)
        lineTo(22.0f, 9.24f)
        lineToRelative(-7.19f, -0.61f)
        lineTo(12.0f, 2.0f)
        lineTo(9.19f, 8.63f)
        lineTo(2.0f, 9.24f)
        lineToRelative(5.46f, 4.73f)
        lineTo(5.82f, 21.0f)
        close()
        }
        }
    }

    val StarBorder: ImageVector by lazy {
        weatherIcon(name = "Filled.StarBorder") {
        weatherPath {
        moveTo(22.0f, 9.24f)
        lineToRelative(-7.19f, -0.62f)
        lineTo(12.0f, 2.0f)
        lineTo(9.19f, 8.63f)
        lineTo(2.0f, 9.24f)
        lineToRelative(5.46f, 4.73f)
        lineTo(5.82f, 21.0f)
        lineTo(12.0f, 17.27f)
        lineTo(18.18f, 21.0f)
        lineToRelative(-1.63f, -7.03f)
        lineTo(22.0f, 9.24f)
        close()
        moveTo(12.0f, 15.4f)
        lineToRelative(-3.76f, 2.27f)
        lineToRelative(1.0f, -4.28f)
        lineToRelative(-3.32f, -2.88f)
        lineToRelative(4.38f, -0.38f)
        lineTo(12.0f, 6.1f)
        lineToRelative(1.71f, 4.04f)
        lineToRelative(4.38f, 0.38f)
        lineToRelative(-3.32f, 2.88f)
        lineToRelative(1.0f, 4.28f)
        lineTo(12.0f, 15.4f)
        close()
        }
        }
    }

    val Notifications: ImageVector by lazy {
        weatherIcon(name = "Filled.Notifications") {
        weatherPath {
        moveTo(12.0f, 22.0f)
        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
        horizontalLineToRelative(-4.0f)
        curveToRelative(0.0f, 1.1f, 0.89f, 2.0f, 2.0f, 2.0f)
        close()
        moveTo(18.0f, 16.0f)
        verticalLineToRelative(-5.0f)
        curveToRelative(0.0f, -3.07f, -1.64f, -5.64f, -4.5f, -6.32f)
        lineTo(13.5f, 4.0f)
        curveToRelative(0.0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
        reflectiveCurveToRelative(-1.5f, 0.67f, -1.5f, 1.5f)
        verticalLineToRelative(0.68f)
        curveTo(7.63f, 5.36f, 6.0f, 7.92f, 6.0f, 11.0f)
        verticalLineToRelative(5.0f)
        lineToRelative(-2.0f, 2.0f)
        verticalLineToRelative(1.0f)
        horizontalLineToRelative(16.0f)
        verticalLineToRelative(-1.0f)
        lineToRelative(-2.0f, -2.0f)
        close()
        }
        }
    }

    val Whatshot: ImageVector by lazy {
        weatherIcon(name = "Filled.Whatshot") {
        weatherPath {
        moveTo(13.5f, 0.67f)
        reflectiveCurveToRelative(0.74f, 2.65f, 0.74f, 4.8f)
        curveToRelative(0.0f, 2.06f, -1.35f, 3.73f, -3.41f, 3.73f)
        curveToRelative(-2.07f, 0.0f, -3.63f, -1.67f, -3.63f, -3.73f)
        lineToRelative(0.03f, -0.36f)
        curveTo(5.21f, 7.51f, 4.0f, 10.62f, 4.0f, 14.0f)
        curveToRelative(0.0f, 4.42f, 3.58f, 8.0f, 8.0f, 8.0f)
        reflectiveCurveToRelative(8.0f, -3.58f, 8.0f, -8.0f)
        curveTo(20.0f, 8.61f, 17.41f, 3.8f, 13.5f, 0.67f)
        close()
        moveTo(11.71f, 19.0f)
        curveToRelative(-1.78f, 0.0f, -3.22f, -1.4f, -3.22f, -3.14f)
        curveToRelative(0.0f, -1.62f, 1.05f, -2.76f, 2.81f, -3.12f)
        curveToRelative(1.77f, -0.36f, 3.6f, -1.21f, 4.62f, -2.58f)
        curveToRelative(0.39f, 1.29f, 0.59f, 2.65f, 0.59f, 4.04f)
        curveToRelative(0.0f, 2.65f, -2.15f, 4.8f, -4.8f, 4.8f)
        close()
        }
        }
    }

    val Tune: ImageVector by lazy {
        weatherIcon(name = "Filled.Tune") {
        weatherPath {
        moveTo(3.0f, 17.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(6.0f)
        verticalLineToRelative(-2.0f)
        lineTo(3.0f, 17.0f)
        close()
        moveTo(3.0f, 5.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(10.0f)
        lineTo(13.0f, 5.0f)
        lineTo(3.0f, 5.0f)
        close()
        moveTo(13.0f, 21.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(8.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(-8.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(6.0f)
        horizontalLineToRelative(2.0f)
        close()
        moveTo(7.0f, 9.0f)
        verticalLineToRelative(2.0f)
        lineTo(3.0f, 11.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(4.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(2.0f)
        lineTo(9.0f, 9.0f)
        lineTo(7.0f, 9.0f)
        close()
        moveTo(21.0f, 13.0f)
        verticalLineToRelative(-2.0f)
        lineTo(11.0f, 11.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(10.0f)
        close()
        moveTo(15.0f, 9.0f)
        horizontalLineToRelative(2.0f)
        lineTo(17.0f, 7.0f)
        horizontalLineToRelative(4.0f)
        lineTo(21.0f, 5.0f)
        horizontalLineToRelative(-4.0f)
        lineTo(17.0f, 3.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(6.0f)
        close()
        }
        }
    }

}

private fun weatherIcon(
    name: String,
    autoMirror: Boolean = false,
    block: ImageVector.Builder.() -> ImageVector.Builder,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
    autoMirror = autoMirror,
).block().build()

private fun ImageVector.Builder.weatherPath(
    fillAlpha: Float = 1f,
    strokeAlpha: Float = 1f,
    pathFillType: PathFillType = DefaultFillType,
    pathBuilder: PathBuilder.() -> Unit,
): ImageVector.Builder = path(
    fill = SolidColor(Color.Black),
    fillAlpha = fillAlpha,
    stroke = null,
    strokeAlpha = strokeAlpha,
    strokeLineWidth = 1f,
    strokeLineCap = StrokeCap.Butt,
    strokeLineJoin = StrokeJoin.Bevel,
    strokeLineMiter = 1f,
    pathFillType = pathFillType,
    pathBuilder = pathBuilder,
)
