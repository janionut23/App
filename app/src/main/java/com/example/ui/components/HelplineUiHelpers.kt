package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.SignalCrimsonContainer
import com.example.ui.theme.SignalCrimsonDark
import com.example.ui.theme.SignalCrimsonDarkContainer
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
        ServiceType.EMERGENCY -> ServiceVisualStyle(
            icon = Icons.Rounded.LocalPolice,
            accentColor = if (dark) SignalCrimsonDark else SignalCrimson,
            containerColor = if (dark) SignalCrimsonDarkContainer else SignalCrimsonContainer,
            onContainerColor = if (dark) Color(0xFFFFDAD6) else Color(0xFF7F1D1D)
        )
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
        ServiceType.CHILD_YOUTH -> ServiceVisualStyle(
            icon = Icons.Rounded.ChildCare,
            accentColor = if (dark) PersonalPlumDark else PersonalPlum,
            containerColor = if (dark) Color(0xFF3B1459) else Color(0xFFF3E8FF),
            onContainerColor = if (dark) Color(0xFFF3E8FF) else Color(0xFF581C87)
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
