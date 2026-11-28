package com.example.bladebarber.features.admin.presentation.views

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import com.example.bladebarber.R
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AdminSection(val titleResId: Int, val categoryResId: Int, val icon: ImageVector) {
    object Welcome : AdminSection(R.string.admin_nav_welcome, R.string.admin_category_main, Icons.Default.Dashboard)
    object ProfileView : AdminSection(R.string.admin_nav_view_profile, R.string.admin_category_account, Icons.Default.Person)
    object ProfileEdit : AdminSection(R.string.admin_nav_edit_profile, R.string.admin_category_account, Icons.Default.Edit)
    object ChangePass : AdminSection(R.string.admin_nav_change_password, R.string.admin_category_account, Icons.Default.Lock)
    object PostsWall : AdminSection(R.string.admin_nav_wall, R.string.admin_category_posts, Icons.AutoMirrored.Filled.Article)
    object PostCreate : AdminSection(R.string.admin_nav_new_post, R.string.admin_category_posts, Icons.Default.AddCircle)
    object BarbersList : AdminSection(R.string.admin_nav_barber_list, R.string.admin_category_barbers, Icons.Default.Group)
    object NovedadesAdmin : AdminSection(R.string.admin_nav_manage_notices, R.string.admin_category_barbers, Icons.Default.NotificationsActive)
    object BarberRegister : AdminSection(R.string.admin_nav_register_barber, R.string.admin_category_barbers, Icons.Default.PersonAdd)
    object Agenda : AdminSection(R.string.admin_nav_view_schedule, R.string.admin_category_schedule, Icons.Default.CalendarMonth)
    object Schedule : AdminSection(R.string.admin_nav_assign_schedule, R.string.admin_category_schedule, Icons.Default.Schedule)
    object Barberia : AdminSection(R.string.admin_nav_shop_status, R.string.admin_category_shop, Icons.Default.Store)
    object ServiceRegister : AdminSection(R.string.admin_nav_register_service, R.string.admin_category_services, Icons.Default.PostAdd)
    object ServicesList : AdminSection(R.string.admin_nav_view_services, R.string.admin_category_services, Icons.AutoMirrored.Filled.List)
    object FilaConfig : AdminSection(R.string.admin_nav_virtual_queue, R.string.admin_category_queue, Icons.Default.Queue)
    object Promociones : AdminSection(R.string.admin_nav_promotions, R.string.promotions_upper, Icons.Default.LocalOffer)
    object HistorialBarberos : AdminSection(R.string.admin_nav_barber_history, R.string.admin_category_loyalty, Icons.Default.History)
    object FidelidadConfig : AdminSection(R.string.admin_nav_loyalty, R.string.admin_category_loyalty, Icons.Default.CardGiftcard)
    object Notificaciones : AdminSection(R.string.notifications, R.string.admin_category_loyalty, Icons.Default.Notifications)
    object Comisiones : AdminSection(R.string.admin_nav_commissions, R.string.admin_category_finance, Icons.Default.Percent)
    object Reportes : AdminSection(R.string.admin_nav_reports, R.string.admin_category_finance, Icons.Default.BarChart)
    object Ingresos : AdminSection(R.string.admin_nav_income, R.string.admin_category_finance, Icons.Default.AttachMoney)
    object InventarioEgresos : AdminSection(R.string.admin_nav_inventory_expenses, R.string.admin_category_finance, Icons.Default.Inventory)
}
