package de.robnice.alarmstrong.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.Deck
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Roofing
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.filled.Yard
import androidx.compose.ui.graphics.vector.ImageVector
import de.robnice.alarmstrong.R

/** Icons to choose from for a panel. The names are stored in the settings and in exports: do not rename them. */
enum class PanelIcon(val image: ImageVector, val label: Int) {
    HOUSE(Icons.Filled.Home, R.string.panel_icon_house),
    APARTMENT(Icons.Filled.Apartment, R.string.panel_icon_apartment),
    COTTAGE(Icons.Filled.Cottage, R.string.panel_icon_cottage),
    LIVING_ROOM(Icons.Filled.Weekend, R.string.panel_icon_living_room),
    BEDROOM(Icons.Filled.Bed, R.string.panel_icon_bedroom),
    CHILDREN(Icons.Filled.ChildCare, R.string.panel_icon_children),
    KITCHEN(Icons.Filled.Restaurant, R.string.panel_icon_kitchen),
    BASEMENT(Icons.Filled.Stairs, R.string.panel_icon_basement),
    ATTIC(Icons.Filled.Roofing, R.string.panel_icon_attic),
    DOOR(Icons.Filled.DoorFront, R.string.panel_icon_door),
    GARAGE(Icons.Filled.Garage, R.string.panel_icon_garage),
    CAR(Icons.Filled.DirectionsCar, R.string.panel_icon_car),
    GARDEN(Icons.Filled.Yard, R.string.panel_icon_garden),
    TERRACE(Icons.Filled.Deck, R.string.panel_icon_terrace),
    POOL(Icons.Filled.Pool, R.string.panel_icon_pool),
    OFFICE(Icons.Filled.Computer, R.string.panel_icon_office),
    SHOP(Icons.Filled.Store, R.string.panel_icon_shop),
    WAREHOUSE(Icons.Filled.Warehouse, R.string.panel_icon_warehouse),
    SHIELD(Icons.Filled.Shield, R.string.panel_icon_shield),
    LOCK(Icons.Filled.Lock, R.string.panel_icon_lock);

    companion object {
        /** Null for no icon, and for one this version does not know (settings of a newer version). */
        fun of(name: String?): PanelIcon? = entries.find { it.name == name }
    }
}
