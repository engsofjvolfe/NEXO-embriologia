package org.nexo.motor.app.ui

import org.nexo.motor.core.content.ContentEvent
import org.nexo.motor.core.content.ContentInstance
import org.nexo.motor.core.content.ContentTheme
import org.nexo.motor.core.content.Frame
import org.nexo.motor.core.hierarchy.Ordering

// Construtores de domínio (ContentEvent/ContentTheme/ContentInstance), montados objeto a objeto --
// diferente de ContentPackageTestFixtures.kt, que monta o manifesto JSON/zip que um pacote real
// precisaria ter. Compartilhado entre NavigationEntriesTest.kt e SessionViewModelTest.kt, em vez de
// cada um montar a própria árvore de teste à parte (achado de revisão).

internal fun domainEvent(
    name: String,
    ordering: Ordering = Ordering.Standalone,
    zeroMarkImage: String = "zero.png",
    hintEnabled: Boolean = false,
    hintContent: String? = null,
    frames: List<Frame> = emptyList(),
) = ContentEvent(
    name = name,
    ordering = ordering,
    zeroMarkImage = zeroMarkImage,
    hintEnabled = hintEnabled,
    hintContent = hintContent,
    frames = frames,
)

internal fun domainTheme(
    name: String,
    events: List<ContentEvent>,
    ordering: Ordering = Ordering.Standalone,
) = ContentTheme(name = name, ordering = ordering, events = events)

internal fun domainInstance(
    name: String,
    themes: List<ContentTheme>,
    retentionPeriod: String = "P6M",
    collectionPurpose: String = "Acompanhar o progresso e gerar o relatório individual",
) = ContentInstance(
    name = name,
    retentionPeriod = retentionPeriod,
    collectionPurpose = collectionPurpose,
    themes = themes,
)
