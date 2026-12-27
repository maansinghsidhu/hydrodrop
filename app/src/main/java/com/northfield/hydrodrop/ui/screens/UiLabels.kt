package com.northfield.hydrodrop.ui.screens

import androidx.annotation.StringRes
import com.northfield.hydrodrop.R
import com.northfield.hydrodrop.domain.FixtureType

@StringRes
fun FixtureType.labelRes(): Int = when (this) {
    FixtureType.LAVATORY -> R.string.fix_lavatory
    FixtureType.WC_TANK -> R.string.fix_wc_tank
    FixtureType.WC_VALVE -> R.string.fix_wc_valve
    FixtureType.SHOWER -> R.string.fix_shower
    FixtureType.KITCHEN_SINK -> R.string.fix_kitchen_sink
    FixtureType.DISHWASHER -> R.string.fix_dishwasher
    FixtureType.CLOTHES_WASHER -> R.string.fix_clothes_washer
    FixtureType.BATHTUB -> R.string.fix_bathtub
    FixtureType.HOSE_BIBB -> R.string.fix_hose_bibb
    FixtureType.URINAL -> R.string.fix_urinal
    FixtureType.FLOOR_DRAIN -> R.string.fix_floor_drain
    FixtureType.LAUNDRY_TUB -> R.string.fix_laundry_tub
}
