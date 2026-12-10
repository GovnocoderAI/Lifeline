package com.lifeline.app.feature.stats.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.lifeline.app.feature.stats.StatsBucket
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import kotlin.math.roundToInt

@Composable
fun RatingLineChart(
    buckets: List<StatsBucket>,
    modifier: Modifier = Modifier
) {
    val points = remember(buckets) {
        buckets.mapIndexedNotNull { index, bucket ->
            bucket.averageRating?.let { index to it }
        }
    }
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(points) {
        modelProducer.runTransaction {
            lineSeries {
                series(
                    points.map { it.first.toFloat() },
                    points.map { it.second.toFloat() }
                )
            }
        }
    }

    val bottomFormatter = remember(buckets) {
        CartesianValueFormatter { _, x, _ ->
            val index = x.roundToInt()
            buckets.getOrNull(index)?.label ?: index.toString()
        }
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(),
            startAxis = VerticalAxis.rememberStart(),
            bottomAxis = HorizontalAxis.rememberBottom(valueFormatter = bottomFormatter)
        ),
        modelProducer = modelProducer,
        modifier = modifier
    )
}
