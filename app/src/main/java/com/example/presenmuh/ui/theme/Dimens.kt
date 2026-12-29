package com.example.presenmuh.ui.theme

import androidx.annotation.DimenRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.example.presenmuh.R

@Composable
@ReadOnlyComposable
fun textDimenResource(@DimenRes id: Int): TextUnit =
    with(LocalDensity.current) { dimensionResource(id).toSp() }

/**
 * Compose dimension & typography-size tokens backed directly by res/values/dimens.xml.
 */
object Dimens {
    val SpaceXxxs: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_xxxs)
    val SpaceXxs: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_xxs)
    val SpaceXs: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_xs)
    val Space5: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_5)
    val SpaceSm: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_sm)
    val SpaceMd: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_md)
    val Space10: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_10)
    val Space12: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_12)
    val Space14: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_14)
    val SpaceLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_lg)
    val Space18: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_18)
    val Space20: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_20)
    val Space22: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_22)
    val Space24: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_24)
    val Space26: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_26)
    val Space28: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_28)
    val SpaceXl: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_xl)
    val SpaceVerticalLogin: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_vertical_login)
    val SpaceFabBottom: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_fab_bottom)
    val SpaceCtaBottom: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_cta_bottom)
    val SpaceDoubleFabBottom: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.space_double_fab_bottom)

    val StrokeHairline: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.stroke_hairline)
    val StrokeMedium: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.stroke_medium)
    val StrokeProgress: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.stroke_progress)
    val ShadowNav: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.shadow_nav)

    val RadiusSm: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_sm)
    val RadiusField: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_field)
    val RadiusMd: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_md)
    val RadiusCard: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_card)
    val RadiusLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_lg)
    val RadiusDialog: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_dialog)
    val RadiusDialogLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_dialog_lg)
    val RadiusPill: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.radius_pill)

    val IconMini: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_mini)
    val IconSm: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_sm)
    val IconMd: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_md)
    val IconLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_lg)
    val IconLogoUmy: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_logo_umy)
    val IconLogoApp: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.icon_logo_app)
    val SizeBackBtn: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_back_btn)
    val SizeStepperBtn: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_stepper_btn)
    val WidthStepperValue: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.width_stepper_value)
    val SizeBtnHeight: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_btn_height)
    val SizeBrandBox: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_brand_box)
    val SizeTarifLabelWidth: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_tarif_label_width)
    val SizeAvatarMd: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_avatar_md)
    val SizeAvatarLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.size_avatar_lg)
    val DialogMaxHeightMd: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.dialog_max_height_md)
    val DialogMaxHeightLg: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.dialog_max_height_lg)
    val DialogMaxHeightXl: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.dialog_max_height_xl)

    val WidthEmptyTable: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.width_empty_table)
    val TableJadwalWidth: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.table_jadwal_width)
    val ColJadwalHari: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_jadwal_hari)
    val ColJadwalJam: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_jadwal_jam)
    val ColJadwalMk: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_jadwal_mk)
    val ColJadwalKelas: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_jadwal_kelas)
    val ColJadwalRuangan: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_jadwal_ruangan)
    val ColJadwalAction: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_jadwal_action)

    val TableRekapWidth: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.table_rekap_width)
    val ColRekapTanggal: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_rekap_tanggal)
    val ColRekapNama: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_rekap_nama)
    val ColRekapMk: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_rekap_mk)
    val ColRekapSemester: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_rekap_semester)
    val ColRekapTa: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_rekap_ta)
    val ColRekapStatus: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_rekap_status)
    val ColRekapKehadiran: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_rekap_kehadiran)
    val ColRekapGaji: Dp @Composable @ReadOnlyComposable get() = dimensionResource(R.dimen.col_rekap_gaji)

    val TextMicro: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_micro)
    val TextXxs: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_xxs)
    val TextXs: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_xs)
    val TextSm: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_sm)
    val TextMd: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_md)
    val TextBase: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_base)
    val TextLg: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_lg)
    val TextSubtitle: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_subtitle)
    val TextDialogTitle: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_dialog_title)
    val TextPickerYear: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_picker_year)
    val TextDialogTitleLg: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_dialog_title_lg)
    val TextSection: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_section)
    val TextHeader: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_header)
    val TextBrand: TextUnit @Composable @ReadOnlyComposable get() = textDimenResource(R.dimen.text_brand)
}
