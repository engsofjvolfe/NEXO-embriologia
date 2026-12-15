package org.nexo.motor.app.ui

import org.nexo.motor.core.content.ContentViolation
import org.nexo.motor.core.hierarchy.HierarchyViolation

// Formato "caminho: motivo", já usado em ImportContentScreenTest.kt antes desta função existir.
internal fun ContentViolation.toDisplayText(): String = when (this) {
    is ContentViolation.InvalidManifest -> reason
    is ContentViolation.InvalidTheme -> "$path: $reason"
    is ContentViolation.InvalidEvent -> "$path: $reason"
    is ContentViolation.InvalidFrame -> "$path: $reason"
    is ContentViolation.DuplicateTagId -> "identificador \"$tagId\" repetido em: ${framePaths.joinToString(", ")}"
    is ContentViolation.Hierarchy -> violation.toDisplayText()
}

internal fun HierarchyViolation.toDisplayText(): String = when (this) {
    is HierarchyViolation.DuplicateThemeName -> "$instanceName: tema \"$name\" repetido"
    is HierarchyViolation.DuplicateEventName -> "$instanceName.$themeName: evento \"$name\" repetido"
    is HierarchyViolation.NonContiguousThemePositions -> "$instanceName: posição de tema com buraco ou repetida ($positions)"
    is HierarchyViolation.NonContiguousEventPositions -> "$instanceName.$themeName: posição de evento com buraco ou repetida ($positions)"
}
