package com.javdc.tussapp.data.local.mapper

import com.javdc.tussapp.data.local.model.CardDBO
import com.javdc.tussapp.data.local.model.CardUpdateFromRemoteDBO
import com.javdc.tussapp.data.local.model.DateVersionDBO
import com.javdc.tussapp.data.local.model.FavoriteStopDBO
import com.javdc.tussapp.data.local.model.LineDBO
import com.javdc.tussapp.data.local.model.StopDBO
import com.javdc.tussapp.data.local.model.StopWithLinesDBO
import com.javdc.tussapp.domain.model.Card
import com.javdc.tussapp.domain.model.CardType
import com.javdc.tussapp.domain.model.DateVersion
import com.javdc.tussapp.domain.model.FavoriteStop
import com.javdc.tussapp.domain.model.Stop
import com.javdc.tussapp.domain.model.StopLine
import java.time.LocalDate

fun FavoriteStopDBO.toDomain() = FavoriteStop(
    code = code,
)

fun StopWithLinesDBO.toDomain() = Stop(
    code = stop.code,
    description = stop.description,
    lines = lines.map { it.toDomain() },
)

fun LineDBO.toDomain() = StopLine(
    id = id,
    label = label,
    color = color,
)

fun Stop.toDBO() = StopDBO(
    code = code,
    description = description,
)

fun StopLine.toDBO() = LineDBO(
    id = id,
    label = label,
    color = color,
)

fun Card.toDBO() = CardDBO(
    cardNumber = cardNumber,
    customName = customName,
    serialNumber = serialNumber,
    passCode = cardType?.passCode,
    passName = passName,
    lastOperation = lastOperation,
    validFrom = validFrom,
    validTo = validTo,
    extensionFrom = extensionFrom,
    extensionTo = extensionTo,
    eurosBalance = eurosBalance,
    tripsBalance = tripsBalance,
    resultCode = resultCode,
    alertCode = alertCode,
    expiry = expiry,
)

fun Card.toUpdateFromRemoteDBO() = CardUpdateFromRemoteDBO(
    cardNumber = cardNumber,
    serialNumber = serialNumber,
    passCode = cardType?.passCode,
    passName = passName,
    lastOperation = lastOperation,
    validFrom = validFrom,
    validTo = validTo,
    extensionFrom = extensionFrom,
    extensionTo = extensionTo,
    eurosBalance = eurosBalance,
    tripsBalance = tripsBalance,
    resultCode = resultCode,
    alertCode = alertCode,
    expiry = expiry,
)

fun CardDBO.toDomain() = Card(
    cardNumber = cardNumber,
    customName = customName,
    serialNumber = serialNumber,
    cardType = passCode?.let { CardType.getByCode(it) },
    passName = passName,
    lastOperation = lastOperation,
    validFrom = validFrom,
    validTo = validTo,
    extensionFrom = extensionFrom,
    extensionTo = extensionTo,
    eurosBalance = eurosBalance,
    tripsBalance = tripsBalance,
    resultCode = resultCode,
    alertCode = alertCode,
    expiry = expiry,
)

fun DateVersion.toDBO() = DateVersionDBO(
    date = date.toString(),
    version = version,
)

fun DateVersionDBO.toDomain() = DateVersion(
    date = LocalDate.parse(date),
    version = version,
)
