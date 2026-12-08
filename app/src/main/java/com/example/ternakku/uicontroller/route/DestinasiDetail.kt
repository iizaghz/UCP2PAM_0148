package com.example.ternakku.uicontroller.route

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail"
    override val titleRes = "Detail Hewan"

    const val itemIdArg = "idHewan"

    val routeWithArgs =
        "$route/{$itemIdArg}"
}