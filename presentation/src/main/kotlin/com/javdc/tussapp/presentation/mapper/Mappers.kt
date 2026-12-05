package com.javdc.tussapp.presentation.mapper

import android.graphics.Color
import androidx.core.graphics.toColorInt
import com.javdc.tussapp.common.util.tryOrNull
import com.javdc.tussapp.domain.model.Card
import com.javdc.tussapp.domain.model.Destination
import com.javdc.tussapp.domain.model.Line
import com.javdc.tussapp.domain.model.LinesResponse
import com.javdc.tussapp.domain.model.StopEstimatesResponse
import com.javdc.tussapp.presentation.model.CardVO
import com.javdc.tussapp.presentation.model.DestinationVO
import com.javdc.tussapp.presentation.model.LineVO
import com.javdc.tussapp.presentation.model.LinesInfoVO
import com.javdc.tussapp.presentation.model.StopEstimateVO
import com.javdc.tussapp.presentation.model.StopEstimatesInfoVO
import com.javdc.tussapp.presentation.util.toFormattedEurosString

fun LinesResponse.toVO() = LinesInfoVO(
    date = date,
    availableLines = availableLines.map { it.toVO() },
)

fun Line.toVO() = LineVO(
    id = id,
    label = label,
    color = tryOrNull { color?.toColorInt() } ?: Color.BLACK,
    description = description,
    schedule = destinations.firstOrNull()?.let {
        "${it.startTime} - ${it.endTime}"
    },
    destinations = destinations.map { it.toVO() },
)

fun Destination.toVO() = DestinationVO(
    direction = direction,
    destinationName = destinationName,
)

fun Card.toVO() = CardVO(
    cardNumber = cardNumber,
    customName = customName,
    passName = passName,
    expiry = expiry,
    primaryColorInt = tryOrNull { cardType?.primaryColor?.toColorInt() } ?: "#a50034".toColorInt(),
    secondaryColorInt = tryOrNull { cardType?.secondaryColor?.toColorInt() } ?: "#ffffff".toColorInt(),
    eurosBalance = eurosBalance?.toFormattedEurosString(),
    tripsBalance = tripsBalance,
)

fun StopEstimatesResponse.toVO() = StopEstimatesInfoVO(
    description = description,
    latLng = latLng,
    estimates = matchingLines.flatMap { line ->
        val lineColor = tryOrNull { line.color?.toColorInt() } ?: Color.BLACK
        line.estimates.map { estimate ->
            StopEstimateVO(
                vehicle = estimate.vehicle,
                lineLabel = line.label,
                lineColor = lineColor,
                destination = estimate.destination,
                seconds = estimate.seconds,
            )
        }
    }.sortedBy { estimate ->
        estimate.seconds.takeUnless { it == -1800 } ?: Int.MAX_VALUE
    },
)
