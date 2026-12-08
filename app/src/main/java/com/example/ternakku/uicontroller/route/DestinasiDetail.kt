package com.example.ternakku.uicontroller.route

import com.example.ternakku.R

object DestinasiDetail : DestinasiNavigasi {

    override val route = "detail"
    override val titleRes = R.string.detail_hewan

    const val itemIdArg = "idHewan"

    val routeWithArgs = "$route/{$itemIdArg}"
}