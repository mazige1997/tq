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
