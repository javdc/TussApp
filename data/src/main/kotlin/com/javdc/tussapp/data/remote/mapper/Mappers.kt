package com.javdc.tussapp.data.remote.mapper

import com.javdc.tussapp.common.util.safeLet
import com.javdc.tussapp.common.util.serverDateFormatter
import com.javdc.tussapp.common.util.serverDateTimeFormatter
import com.javdc.tussapp.common.util.toLocalDateTime
import com.javdc.tussapp.common.util.tryOrNull
import com.javdc.tussapp.data.remote.model.CardDTO
import com.javdc.tussapp.data.remote.model.DateVersionDTO
import com.javdc.tussapp.data.remote.model.DestinationDTO
import com.javdc.tussapp.data.remote.model.EstimateDTO
import com.javdc.tussapp.data.remote.model.LineDTO
import com.javdc.tussapp.data.remote.model.LineStopDTO
import com.javdc.tussapp.data.remote.model.LineWithEstimatesDTO
import com.javdc.tussapp.data.remote.model.LinesResponseDTO
import com.javdc.tussapp.data.remote.model.NoticeDTO
import com.javdc.tussapp.data.remote.model.NoticeLineDTO
import com.javdc.tussapp.data.remote.model.NoticeStopDTO
import com.javdc.tussapp.data.remote.model.NoticesResponseDTO
import com.javdc.tussapp.data.remote.model.PositionDTO
import com.javdc.tussapp.data.remote.model.StopDTO
import com.javdc.tussapp.data.remote.model.StopEstimatesResponseDTO
import com.javdc.tussapp.data.remote.model.StopLineDTO
import com.javdc.tussapp.domain.model.Card
import com.javdc.tussapp.domain.model.CardType
import com.javdc.tussapp.domain.model.DateVersion
import com.javdc.tussapp.domain.model.Destination
import com.javdc.tussapp.domain.model.Estimate
import com.javdc.tussapp.domain.model.Line
import com.javdc.tussapp.domain.model.LineStop
import com.javdc.tussapp.domain.model.LineWithEstimates
import com.javdc.tussapp.domain.model.LinesResponse
import com.javdc.tussapp.domain.model.Notice
import com.javdc.tussapp.domain.model.NoticeLine
import com.javdc.tussapp.domain.model.NoticeStop
import com.javdc.tussapp.domain.model.Stop
import com.javdc.tussapp.domain.model.StopEstimatesResponse
import com.javdc.tussapp.domain.model.StopLine
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

fun NoticesResponseDTO.toDomain(): List<Notice> =
    notices?.map { it.toDomain() }.orEmpty()

fun NoticeDTO.toDomain() = Notice(
    noticeId = noticeId,
    title = title,
    description = description,
    url = url,
    lines = lines?.map { it.toDomain() }.orEmpty(),
    stops = stops?.map { it.toDomain() }.orEmpty(),
    startDate = tryOrNull { startDate?.toLocalDateTime() },
    endDate = tryOrNull { endDate?.toLocalDateTime() },
    imageBase64 = imageBase64,
    bigImage = imageType != 1 && !imageBase64.isNullOrBlank(),
    showInHome = showInHome != 0,
)

fun NoticeLineDTO.toDomain() = NoticeLine(
    lineId = lineId,
    name = name,
    label = label,
    color = color,
)

fun NoticeStopDTO.toDomain() = NoticeStop(
    stopId = stopId,
    name = name,
)

fun StopEstimatesResponseDTO.toDomain() = StopEstimatesResponse(
    code = code,
    description = description?.text,
    latLng = position?.toDomain(),
    matchingLines = matchingLines?.map { it.toDomain() }.orEmpty(),
)

fun PositionDTO.toDomain() = safeLet(lat, long) { lat, long ->
    Pair(lat / 1000000.toDouble(), long / 1000000.toDouble())
}

fun LineWithEstimatesDTO.toDomain() = LineWithEstimates(
    id = id,
    label = label,
    color = color,
    estimates = estimates?.map { it.toDomain() }?.sortedBy { it.seconds }.orEmpty(),
)

fun EstimateDTO.toDomain() = Estimate(
    vehicle = vehicle,
    destination = destination?.text?.removeSuffix(" - ÚLTIMO BUS")?.removeSuffix(".")?.trim(),
    distance = distance,
    seconds = seconds,
    isLast = attributes.contains("ultimo_bus"),
)

fun CardDTO.toDomain(cardNumber: Long?) = Card(
    cardNumber = cardNumber ?: serialNumber,
    customName = null,
    serialNumber = serialNumber,
    cardType = CardType.getByCode(passCode),
    passName = passName,
    lastOperation = lastOperation,
    validFrom = validFrom,
    validTo = validTo,
    extensionFrom = extensionFrom,
    extensionTo = extensionTo,
    eurosBalance = moneyBalance?.toFloat()?.div(1000),
    tripsBalance = tripsBalance,
    resultCode = resultCode,
    alertCode = alertCode,
    expiry = expiry?.takeIf { it.isNotBlank() }?.takeIf { it != "31/12/2063" },
)

fun StopDTO.toDomain() = Stop(
    code = code,
    description = description?.text,
    lines = lines?.map { it.toDomain() }.orEmpty(),
)

fun StopLineDTO.toDomain() = StopLine(
    id = id,
    label = label,
    color = color,
)

fun LinesResponseDTO.toDomain() = LinesResponse(
    date = tryOrNull { LocalDateTime.parse(date, serverDateTimeFormatter) },
    availableLines = availableLines?.map { it.toDomain() }.orEmpty(),
)

fun LineDTO.toDomain() = Line(
    id = id,
    label = label,
    subline = subline,
    description = description?.text,
    color = color,
    destinations = destinations?.map { it.toDomain() }.orEmpty(),
)

fun DestinationDTO.toDomain() = Destination(
    direction = direction,
    destinationName = destination?.text,
    startTime = startTime,
    endTime = endTime,
)

fun List<DateVersionDTO>.toDomain(): List<DateVersion> =
    mapNotNull { it.toDomain() }

fun DateVersionDTO.toDomain(): DateVersion? =
    tryOrNull { LocalDate.parse(date, serverDateFormatter)?.let { DateVersion(it, version ?: -1) } }

fun LineStopDTO.toDomain() = LineStop(
    code = code,
    description = description?.text,
    startTime = tryOrNull { startTime?.takeIf { it != "-" }?.let { LocalTime.parse(it) } },
    endTime = tryOrNull { endTime?.takeIf { it != "-" }?.let { LocalTime.parse(it) } },
)
