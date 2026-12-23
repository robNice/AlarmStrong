package de.robnice.alarmstrong.data

import de.robnice.alarmstrong.core.alarmo.FoundPanel

/**
 * The settings after taking over the panels that Home Assistant has now, without asking the user:
 * - A renamed panel (same Alarmo area, other entity id) keeps its place, name and icon.
 * - A panel seen for the first time is chosen; one the user has deselected stays deselected.
 * - A missing panel is no longer shown. If it comes back, it is where it was.
 *
 * Without any found panel nothing changes: Home Assistant may still be starting.
 */
fun Settings.withFound(found: List<FoundPanel>): Settings {
    if (found.isEmpty()) return this
    val ids = found.map { it.entityId }.toSet()
    val byArea = found.filter { it.area != null }.associate { it.area to it.entityId }
    val renamed = knownPanels.mapNotNull { (id, area) -> byArea[area]?.takeIf { it != id }?.let { id to it } }.toMap()

    fun <V> Map<String, V>.moved() = filterKeys { it !in renamed } + filterKeys { it in renamed }.mapKeys { renamed.getValue(it.key) }

    val chosen = panels.map { renamed[it] ?: it }.distinct()
    val hidden = hiddenPanels.moved() - chosen.toSet()
    val shown = chosen.filter { it in ids }.toMutableList()
    hidden.filterKeys { it in ids }.entries.sortedBy { it.value }.forEach { (id, place) ->
        shown.add(place.coerceIn(0, shown.size), id)
    }

    val before = knownPanels.moved()
    // Before 0.8.0 the seen panels were not kept. Others than the chosen ones were deselected then,
    // unless a chosen one is missing: it was probably renamed
    val takeNew = before.isNotEmpty() || chosen.isEmpty() || chosen.any { it !in ids }
    val present = found.filter { !it.orphan }
    if (takeNew) shown += present.map { it.entityId }.filter { it !in before && it !in shown }

    return copy(
        panels = shown,
        panelNames = panelNames.moved(),
        panelIcons = panelIcons.moved(),
        knownPanels = before + present.associate { it.entityId to (it.area ?: before[it.entityId].orEmpty()) },
        hiddenPanels = hidden.filterKeys { it !in ids } +
            chosen.withIndex().filter { it.value !in ids }.associate { it.value to it.index }
    )
}
