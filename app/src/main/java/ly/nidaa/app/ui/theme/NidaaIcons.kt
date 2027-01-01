package ly.nidaa.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * 100% custom monoline vector icon set (24dp viewport, 1.75 stroke) — zero system emojis.
 */
object NidaaIcons {

    private fun buildIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    private fun ImageVector.Builder.stroke(pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.75f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathData
        )
    }

    val PrayerTab: ImageVector by lazy {
        buildIcon("PrayerTab") {
            stroke {
                moveTo(3f, 17f)
                horizontalLineTo(21f)
            }
            stroke {
                moveTo(5.5f, 17f)
                arcTo(6.5f, 6.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 18.5f, 17f)
            }
            stroke {
                moveTo(12f, 5f)
                verticalLineTo(7.5f)
            }
            stroke {
                moveTo(6.2f, 9f)
                lineTo(7.8f, 10.6f)
            }
            stroke {
                moveTo(17.8f, 9f)
                lineTo(16.2f, 10.6f)
            }
        }
    }

    val AdhkarTab: ImageVector by lazy {
        buildIcon("AdhkarTab") {
            stroke {
                moveTo(12f, 4.5f)
                arcTo(7.5f, 7.5f, 0f, true, true, 4.5f, 12f)
            }
            stroke {
                moveTo(4.5f, 12f)
                curveTo(4.5f, 7.8f, 7.8f, 4.5f, 12f, 4.5f)
            }
            stroke {
                moveTo(12f, 9f)
                lineTo(14.5f, 12f)
                lineTo(12f, 15f)
                lineTo(9.5f, 12f)
                close()
            }
        }
    }

    val QiblaTab: ImageVector by lazy {
        buildIcon("QiblaTab") {
            stroke {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, true, 11.99f, 3f)
            }
            stroke {
                moveTo(15.6f, 8.4f)
                lineTo(13.5f, 13.5f)
                lineTo(8.4f, 15.6f)
                lineTo(10.5f, 10.5f)
                close()
            }
        }
    }

    val SettingsTab: ImageVector by lazy {
        buildIcon("SettingsTab") {
            stroke { moveTo(4f, 7f); horizontalLineTo(10f) }
            stroke { moveTo(14f, 7f); horizontalLineTo(20f) }
            stroke { moveTo(12f, 5f); arcTo(2f, 2f, 0f, true, true, 11.99f, 5f) }
            stroke { moveTo(4f, 12f); horizontalLineTo(6f) }
            stroke { moveTo(10f, 12f); horizontalLineTo(20f) }
            stroke { moveTo(8f, 10f); arcTo(2f, 2f, 0f, true, true, 7.99f, 10f) }
            stroke { moveTo(4f, 17f); horizontalLineTo(14f) }
            stroke { moveTo(18f, 17f); horizontalLineTo(20f) }
            stroke { moveTo(16f, 15f); arcTo(2f, 2f, 0f, true, true, 15.99f, 15f) }
        }
    }

    val CrescentWave: ImageVector by lazy {
        buildIcon("CrescentWave") {
            stroke {
                moveTo(13.5f, 4.5f)
                curveTo(9f, 4.2f, 5f, 7.6f, 5f, 12f)
                curveTo(5f, 16.4f, 9f, 19.8f, 13.5f, 19.5f)
                curveTo(10.3f, 18.2f, 8.2f, 15.3f, 8.2f, 12f)
                curveTo(8.2f, 8.7f, 10.3f, 5.8f, 13.5f, 4.5f)
                close()
            }
            stroke {
                moveTo(15.6f, 8.5f)
                arcTo(4.6f, 4.6f, 0f, false, true, 15.6f, 15.5f)
            }
            stroke {
                moveTo(18.5f, 6f)
                arcTo(8.2f, 8.2f, 0f, false, true, 18.5f, 18f)
            }
        }
    }

    val LocationPin: ImageVector by lazy {
        buildIcon("LocationPin") {
            stroke {
                moveTo(12f, 21f)
                curveTo(12f, 21f, 6f, 15.2f, 6f, 10f)
                arcTo(6f, 6f, 0f, true, true, 18f, 10f)
                curveTo(18f, 15.2f, 12f, 21f, 12f, 21f)
                close()
            }
            stroke {
                moveTo(12f, 8f)
                arcTo(2f, 2f, 0f, true, true, 11.99f, 8f)
            }
        }
    }

    val GpsCrosshair: ImageVector by lazy {
        buildIcon("GpsCrosshair") {
            stroke { moveTo(12f, 5f); arcTo(7f, 7f, 0f, true, true, 11.99f, 5f) }
            stroke { moveTo(12f, 2f); verticalLineTo(5f) }
            stroke { moveTo(12f, 19f); verticalLineTo(22f) }
            stroke { moveTo(2f, 12f); horizontalLineTo(5f) }
            stroke { moveTo(19f, 12f); horizontalLineTo(22f) }
            stroke { moveTo(12f, 10.5f); arcTo(1.5f, 1.5f, 0f, true, true, 11.99f, 10.5f) }
        }
    }

    val BellActive: ImageVector by lazy {
        buildIcon("BellActive") {
            stroke {
                moveTo(6f, 16f)
                verticalLineTo(11f)
                arcTo(6f, 6f, 0f, true, true, 18f, 11f)
                verticalLineTo(16f)
                lineTo(20f, 18f)
                horizontalLineTo(4f)
                close()
            }
            stroke { moveTo(10f, 20.5f); arcTo(2.2f, 2.2f, 0f, false, false, 14f, 20.5f) }
        }
    }

    val BellSilent: ImageVector by lazy {
        buildIcon("BellSilent") {
            stroke {
                moveTo(6f, 16f)
                verticalLineTo(11f)
                arcTo(6f, 6f, 0f, true, true, 18f, 11f)
                verticalLineTo(16f)
                lineTo(20f, 18f)
                horizontalLineTo(4f)
                close()
            }
            stroke { moveTo(9.5f, 11f); horizontalLineTo(14.5f) }
        }
    }

    val BellOff: ImageVector by lazy {
        buildIcon("BellOff") {
            stroke { moveTo(4f, 4f); lineTo(20f, 20f) }
            stroke { moveTo(9f, 5.8f); arcTo(6f, 6f, 0f, false, true, 18f, 11f); verticalLineTo(14f) }
            stroke { moveTo(6f, 10f); verticalLineTo(16f); lineTo(4f, 18f); horizontalLineTo(15.5f) }
            stroke { moveTo(10f, 20.5f); arcTo(2.2f, 2.2f, 0f, false, false, 14f, 20.5f) }
        }
    }

    val SunFull: ImageVector by lazy {
        buildIcon("SunFull") {
            stroke { moveTo(12f, 8f); arcTo(4f, 4f, 0f, true, true, 11.99f, 8f) }
            stroke { moveTo(12f, 2.5f); verticalLineTo(4.5f) }
            stroke { moveTo(12f, 19.5f); verticalLineTo(21.5f) }
            stroke { moveTo(2.5f, 12f); horizontalLineTo(4.5f) }
            stroke { moveTo(19.5f, 12f); horizontalLineTo(21.5f) }
            stroke { moveTo(5.3f, 5.3f); lineTo(6.8f, 6.8f) }
            stroke { moveTo(17.2f, 17.2f); lineTo(18.7f, 18.7f) }
            stroke { moveTo(18.7f, 5.3f); lineTo(17.2f, 6.8f) }
            stroke { moveTo(6.8f, 17.2f); lineTo(5.3f, 18.7f) }
        }
    }

    val SunriseIcon: ImageVector by lazy {
        buildIcon("SunriseIcon") {
            stroke { moveTo(3f, 17f); horizontalLineTo(21f) }
            stroke { moveTo(7f, 17f); arcTo(5f, 5f, 0f, false, true, 17f, 17f) }
            stroke { moveTo(12f, 5f); verticalLineTo(9f) }
            stroke { moveTo(9.5f, 7.5f); lineTo(12f, 5f); lineTo(14.5f, 7.5f) }
        }
    }

    val SunsetIcon: ImageVector by lazy {
        buildIcon("SunsetIcon") {
            stroke { moveTo(3f, 17f); horizontalLineTo(21f) }
            stroke { moveTo(7f, 17f); arcTo(5f, 5f, 0f, false, true, 17f, 17f) }
            stroke { moveTo(12f, 5f); verticalLineTo(9f) }
            stroke { moveTo(9.5f, 7f); lineTo(12f, 9.5f); lineTo(14.5f, 7f) }
        }
    }

    val MoonIcon: ImageVector by lazy {
        buildIcon("MoonIcon") {
            stroke {
                moveTo(19f, 14.5f)
                arcTo(7.5f, 7.5f, 0f, true, true, 9.5f, 5f)
                arcTo(6f, 6f, 0f, false, false, 19f, 14.5f)
                close()
            }
        }
    }

    val Search: ImageVector by lazy {
        buildIcon("Search") {
            stroke { moveTo(11f, 4.5f); arcTo(6.5f, 6.5f, 0f, true, true, 10.99f, 4.5f) }
            stroke { moveTo(15.8f, 15.8f); lineTo(20f, 20f) }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        buildIcon("ShieldCheck") {
            stroke {
                moveTo(12f, 3f)
                lineTo(19.5f, 6f)
                verticalLineTo(11.5f)
                curveTo(19.5f, 16.5f, 16.2f, 19.7f, 12f, 21f)
                curveTo(7.8f, 19.7f, 4.5f, 16.5f, 4.5f, 11.5f)
                verticalLineTo(6f)
                close()
            }
            stroke { moveTo(9f, 12f); lineTo(11.2f, 14.2f); lineTo(15.5f, 9.8f) }
        }
    }

    val WarningTriangle: ImageVector by lazy {
        buildIcon("WarningTriangle") {
            stroke { moveTo(12f, 4f); lineTo(20.5f, 19f); horizontalLineTo(3.5f); close() }
            stroke { moveTo(12f, 9.5f); verticalLineTo(13.5f) }
            stroke { moveTo(12f, 16.5f); verticalLineTo(16.6f) }
        }
    }

    val CheckCircle: ImageVector by lazy {
        buildIcon("CheckCircle") {
            stroke { moveTo(12f, 3.5f); arcTo(8.5f, 8.5f, 0f, true, true, 11.99f, 3.5f) }
            stroke { moveTo(8.5f, 12f); lineTo(11f, 14.5f); lineTo(15.8f, 9.5f) }
        }
    }

    val Reset: ImageVector by lazy {
        buildIcon("Reset") {
            stroke { moveTo(5f, 12f); arcTo(7f, 7f, 0f, true, true, 7f, 17f) }
            stroke { moveTo(5f, 7f); verticalLineTo(12f); horizontalLineTo(10f) }
        }
    }

    val AudioFile: ImageVector by lazy {
        buildIcon("AudioFile") {
            stroke { moveTo(9f, 17.5f); verticalLineTo(6.5f); lineTo(19f, 4.5f); verticalLineTo(15.5f) }
            stroke { moveTo(7f, 15.5f); arcTo(2f, 2f, 0f, true, true, 6.99f, 15.5f) }
            stroke { moveTo(17f, 13.5f); arcTo(2f, 2f, 0f, true, true, 16.99f, 13.5f) }
        }
    }

    val CalendarIcon: ImageVector by lazy {
        buildIcon("CalendarIcon") {
            stroke { moveTo(4f, 6.5f); horizontalLineTo(20f); verticalLineTo(19.5f); horizontalLineTo(4f); close() }
            stroke { moveTo(4f, 10.5f); horizontalLineTo(20f) }
            stroke { moveTo(8f, 4f); verticalLineTo(7f) }
            stroke { moveTo(16f, 4f); verticalLineTo(7f) }
        }
    }

    val Close: ImageVector by lazy {
        buildIcon("Close") {
            stroke { moveTo(6f, 6f); lineTo(18f, 18f) }
            stroke { moveTo(18f, 6f); lineTo(6f, 18f) }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        buildIcon("ChevronLeft") {
            stroke { moveTo(14.5f, 6f); lineTo(8.5f, 12f); lineTo(14.5f, 18f) }
        }
    }

    val ChevronRight: ImageVector by lazy {
        buildIcon("ChevronRight") {
            stroke { moveTo(9.5f, 6f); lineTo(15.5f, 12f); lineTo(9.5f, 18f) }
        }
    }

    val Plus: ImageVector by lazy {
        buildIcon("Plus") {
            stroke { moveTo(12f, 6f); verticalLineTo(18f) }
            stroke { moveTo(6f, 12f); horizontalLineTo(18f) }
        }
    }

    val Minus: ImageVector by lazy {
        buildIcon("Minus") {
            stroke { moveTo(6f, 12f); horizontalLineTo(18f) }
        }
    }

    val Sparkle: ImageVector by lazy {
        buildIcon("Sparkle") {
            stroke {
                moveTo(12f, 3.5f)
                lineTo(14f, 10f)
                lineTo(20.5f, 12f)
                lineTo(14f, 14f)
                lineTo(12f, 20.5f)
                lineTo(10f, 14f)
                lineTo(3.5f, 12f)
                lineTo(10f, 10f)
                close()
            }
        }
    }

    val Play: ImageVector by lazy {
        buildIcon("Play") {
            stroke { moveTo(7.5f, 5.5f); lineTo(18.5f, 12f); lineTo(7.5f, 18.5f); close() }
        }
    }

    val Stop: ImageVector by lazy {
        buildIcon("Stop") {
            stroke { moveTo(6.5f, 6.5f); horizontalLineTo(17.5f); verticalLineTo(17.5f); horizontalLineTo(6.5f); close() }
        }
    }
}
