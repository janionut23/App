package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Man
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PublishedWithChanges
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Woman
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AvailabilityStatusKind
import com.example.data.OpenStatusState
import com.example.data.ServiceType
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.CivicNavyContainer
import com.example.ui.theme.DisasterAmber
import com.example.ui.theme.DisasterAmberDark
import com.example.ui.theme.MedicalCobalt
import com.example.ui.theme.MedicalCobaltDark
import com.example.ui.theme.PersonalPlum
import com.example.ui.theme.PersonalPlumDark
import com.example.ui.theme.RoadsideSlate
import com.example.ui.theme.RoadsideSlateDark
import com.example.ui.theme.SafetyIndigo
import com.example.ui.theme.SafetyIndigoDark
import com.example.ui.theme.SupportTeal
import com.example.ui.theme.SupportTealContainer
import com.example.ui.theme.SupportTealDark
import com.example.ui.theme.SupportTealDarkContainer

data class ServiceVisualStyle(
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color,
    val onContainerColor: Color
)

@Composable
fun serviceVisualStyle(serviceType: ServiceType): ServiceVisualStyle {
    val dark = isSystemInDarkTheme()
    return when (serviceType) {
        ServiceType.SUICIDE_MENTAL -> ServiceVisualStyle(
            icon = Icons.Rounded.Favorite,
            accentColor = if (dark) SupportTealDark else SupportTeal,
            containerColor = if (dark) SupportTealDarkContainer else SupportTealContainer,
            onContainerColor = if (dark) Color(0xFFD2ECEF) else Color(0xFF00363C)
        )
        ServiceType.DOMESTIC_ABUSE -> ServiceVisualStyle(
            icon = Icons.Rounded.Shield,
            accentColor = if (dark) SafetyIndigoDark else SafetyIndigo,
            containerColor = if (dark) Color(0xFF232056) else Color(0xFFE0E7FF),
            onContainerColor = if (dark) Color(0xFFE0E7FF) else Color(0xFF312E81)
        )
        ServiceType.WOMENS_SUPPORT -> ServiceVisualStyle(
            icon = Icons.Rounded.Woman,
            accentColor = if (dark) Color(0xFFF472B6) else Color(0xFFBE185D),
            containerColor = if (dark) Color(0xFF500724) else Color(0xFFFCE7F3),
            onContainerColor = if (dark) Color(0xFFFCE7F3) else Color(0xFF831843)
        )
        ServiceType.MENS_SUPPORT -> ServiceVisualStyle(
            icon = Icons.Rounded.Man,
            accentColor = if (dark) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
            containerColor = if (dark) Color(0xFF172554) else Color(0xFFDBEAFE),
            onContainerColor = if (dark) Color(0xFFDBEAFE) else Color(0xFF1E3A8A)
        )
        ServiceType.CHILD_YOUTH -> ServiceVisualStyle(
            icon = Icons.Rounded.ChildCare,
            accentColor = if (dark) PersonalPlumDark else PersonalPlum,
            containerColor = if (dark) Color(0xFF3B1459) else Color(0xFFF3E8FF),
            onContainerColor = if (dark) Color(0xFFF3E8FF) else Color(0xFF581C87)
        )
        ServiceType.VETERANS_FORCES -> ServiceVisualStyle(
            icon = Icons.Rounded.MilitaryTech,
            accentColor = if (dark) Color(0xFFA3E635) else Color(0xFF3F6212),
            containerColor = if (dark) Color(0xFF1A2E05) else Color(0xFFECFCCB),
            onContainerColor = if (dark) Color(0xFFECFCCB) else Color(0xFF365314)
        )
        ServiceType.LGBTQ_SUPPORT -> ServiceVisualStyle(
            icon = Icons.Rounded.Diversity3,
            accentColor = if (dark) Color(0xFFA78BFA) else Color(0xFF6D28D9),
            containerColor = if (dark) Color(0xFF2E1065) else Color(0xFFEDE9FE),
            onContainerColor = if (dark) Color(0xFFEDE9FE) else Color(0xFF4C1D95)
        )
        ServiceType.MEDICAL_ADDICTION -> ServiceVisualStyle(
            icon = Icons.Rounded.LocalHospital,
            accentColor = if (dark) MedicalCobaltDark else MedicalCobalt,
            containerColor = if (dark) Color(0xFF103156) else Color(0xFFDBEAFE),
            onContainerColor = if (dark) Color(0xFFD6E8FF) else Color(0xFF1E3A8A)
        )
        ServiceType.HOUSING_DEBT -> ServiceVisualStyle(
            icon = Icons.Rounded.HomeWork,
            accentColor = if (dark) DisasterAmberDark else DisasterAmber,
            containerColor = if (dark) Color(0xFF472B05) else Color(0xFFFEF3C7),
            onContainerColor = if (dark) Color(0xFFFEF3C7) else Color(0xFF78350F)
        )
        ServiceType.LEGAL_RIGHTS -> ServiceVisualStyle(
            icon = Icons.Rounded.Balance,
            accentColor = if (dark) Color(0xFF6EE7B7) else Color(0xFF047857),
            containerColor = if (dark) Color(0xFF064E3B) else Color(0xFFD1FAE5),
            onContainerColor = if (dark) Color(0xFFD1FAE5) else Color(0xFF064E3B)
        )
        ServiceType.REHABILITATION -> ServiceVisualStyle(
            icon = Icons.Rounded.PublishedWithChanges,
            accentColor = if (dark) Color(0xFF38BDF8) else Color(0xFF0369A1),
            containerColor = if (dark) Color(0xFF0C4A6E) else Color(0xFFE0F2FE),
            onContainerColor = if (dark) Color(0xFFE0F2FE) else Color(0xFF0C4A6E)
        )
        ServiceType.OLDER_BEREAVEMENT -> ServiceVisualStyle(
            icon = Icons.Rounded.VolunteerActivism,
            accentColor = if (dark) Color(0xFFFDA4AF) else Color(0xFF9D174D),
            containerColor = if (dark) Color(0xFF500724) else Color(0xFFFCE7F3),
            onContainerColor = if (dark) Color(0xFFFCE7F3) else Color(0xFF831843)
        )
        ServiceType.PERSONAL -> ServiceVisualStyle(
            icon = Icons.Rounded.Person,
            accentColor = if (dark) RoadsideSlateDark else RoadsideSlate,
            containerColor = if (dark) Color(0xFF1E293B) else CivicNavyContainer,
            onContainerColor = if (dark) Color(0xFFE2E8F0) else CivicNavy
        )
    }
}

fun dialPhoneNumber(context: Context, phoneNumber: String): Boolean {
    val sanitized = phoneNumber.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
    if (sanitized.isEmpty()) return false
    return try {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$sanitized")
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

fun sendSmsMessage(context: Context, smsNumber: String, keyword: String?): Boolean {
    val sanitized = smsNumber.filter { it.isDigit() || it == '+' }
    if (sanitized.isEmpty()) return false
    return try {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$sanitized")
            if (!keyword.isNullOrBlank()) {
                putExtra("sms_body", keyword)
            }
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

fun openExternalWebsite(context: Context, url: String): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

fun copyPhoneToClipboard(context: Context, label: String, number: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, number))
}

@Composable
fun OpenStatusPill(
    status: OpenStatusState,
    modifier: Modifier = Modifier
) {
    val dark = isSystemInDarkTheme()
    val (bg, fg, icon) = when (status.kind) {
        AvailabilityStatusKind.OPEN_24_7 -> Triple(
            if (dark) Color(0xFF064E3B) else Color(0xFFD1FAE5),
            if (dark) Color(0xFF6EE7B7) else Color(0xFF065F46),
            Icons.Rounded.CheckCircle
        )
        AvailabilityStatusKind.OPEN_NOW -> Triple(
            if (dark) Color(0xFF134E4A) else Color(0xFFCCFBF1),
            if (dark) Color(0xFF5EEAD4) else Color(0xFF115E59),
            Icons.Rounded.Schedule
        )
        AvailabilityStatusKind.CLOSED_NOW, AvailabilityStatusKind.CHECK_HOURS -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.Schedule
        )
    }

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = status.badgeText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
