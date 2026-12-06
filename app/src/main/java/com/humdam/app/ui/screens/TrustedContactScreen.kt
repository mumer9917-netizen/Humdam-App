package com.humdam.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.humdam.app.data.AccentPalette
import com.humdam.app.data.LanguageMode
import com.humdam.app.data.TrustedContactEntity
import com.humdam.app.ui.theme.HumdamBannerTone
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassEmptyState
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.LiquidGlassStatusBanner
import com.humdam.app.ui.theme.LiquidGlassTextField
import com.humdam.app.ui.theme.LtrIsolated
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentFillColor
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.ui.theme.humdamDialogContainerColor
import com.humdam.app.ui.theme.humdamSwitchColors
import com.humdam.app.util.Phase2Analytics

private data class PendingContactAction(
    val isSms: Boolean,
    val label: String,
    val phoneNumber: String,
    val isOfficialEmergency: Boolean = false
)

@Composable
fun TrustedContactScreen(
    darkTheme: Boolean,
    languageMode: LanguageMode,
    accentPalette: AccentPalette,
    contacts: List<TrustedContactEntity>,
    onSaveContact: (TrustedContactEntity) -> Unit,
    onUpdateContact: (TrustedContactEntity) -> Unit,
    onDeleteContact: (TrustedContactEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isUrdu = languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(accentPalette, darkTheme)

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<TrustedContactEntity?>(null) }
    var nameDraft by remember { mutableStateOf("") }
    var phoneDraft by remember { mutableStateOf("") }
    var relationDraft by remember { mutableStateOf("") }
    var notesDraft by remember { mutableStateOf("") }
    var isPrimaryDraft by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    var deleteTarget by remember { mutableStateOf<TrustedContactEntity?>(null) }
    var pendingAction by remember { mutableStateOf<PendingContactAction?>(null) }
    var statusBanner by remember { mutableStateOf<Pair<HumdamBannerTone, String>?>(null) }

    fun openEditor(existing: TrustedContactEntity? = null) {
        editingContact = existing
        formError = null
        if (existing != null) {
            nameDraft = existing.name
            phoneDraft = existing.phoneNumber
            relationDraft = existing.relationship
            notesDraft = existing.notes
            isPrimaryDraft = existing.isPrimary
        } else {
            nameDraft = ""
            phoneDraft = ""
            relationDraft = ""
            notesDraft = ""
            isPrimaryDraft = contacts.isEmpty()
        }
        showEditorDialog = true
    }

    fun launchConfirmedDialOrSms(action: PendingContactAction) {
        val normalized = Phase2Analytics.normalizePhoneInput(action.phoneNumber)
        val intent = if (action.isSms) {
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$normalized"))
        } else {
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$normalized"))
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(
                context,
                if (isUrdu) "اس ڈیوائس پر یہ ایپ دستیاب نہیں" else "No compatible dialer or messaging app found",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = HumdamSpacing.lg, end = HumdamSpacing.lg, top = HumdamSpacing.md),
        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.xxl)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
        ) {
            LiquidGlassOutlinedButton(
                text = if (isUrdu) "واپس" else "Back",
                onClick = onBack,
                darkTheme = darkTheme,
                icon = Icons.AutoMirrored.Rounded.ArrowBack
            )
            Column(modifier = Modifier.weight(1f)) {
                UrduSafeText(
                    text = if (isUrdu) "بااعتماد رابطے" else "Trusted Contacts",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                UrduSafeText(
                    text = if (isUrdu) {
                        "آپ کے اپنے قریبی عزیز و دوست — 100% آف لائن اور محفوظ"
                    } else {
                        "Personal support contacts saved offline with safe shortcuts"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Strict Safety & Consent Notice
        LiquidGlassInsetSurface(
            darkTheme = darkTheme,
            selected = false,
            showBorder = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) {
                        "مکمل اختیار آپ کے پاس: ہمدم خودکار کال، خودکار پیغام یا لوکیشن شیئر نہیں کرتا۔ کال یا پیغام دبانے پر تصدیق کے بعد صرف آپ کے فون کا ڈائلر یا میسج ایپ کھلتی ہے۔"
                    } else {
                        "User-Controlled Only: Humdam never places automatic calls, sends automatic SMS, or shares your location. Shortcuts always confirm first and open your phone's Dialer or Messages app."
                    },
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        statusBanner?.let { (tone, msg) ->
            LiquidGlassStatusBanner(
                darkTheme = darkTheme,
                tone = tone,
                message = msg,
                onDismiss = { statusBanner = null }
            )
        }

        // SECTION 1: PERSONAL TRUSTED CONTACTS
        LiquidGlassCard(darkTheme = darkTheme) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = accentPrimary)
                    Column(modifier = Modifier.weight(1f)) {
                        UrduSafeText(
                            text = if (isUrdu) "ذاتی بااعتماد رابطے" else "Personal Trusted Contacts",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        UrduSafeText(
                            text = if (isUrdu) {
                                "اہل خانہ، دوست یا دیکھ بھال کرنے والے"
                            } else {
                                "Family, friends, or personal caregivers chosen by you"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                LiquidGlassButton(
                    text = if (isUrdu) "نیا بااعتماد رابطہ شامل کریں" else "Add Trusted Contact",
                    onClick = { openEditor(null) },
                    accentPalette = accentPalette,
                    icon = Icons.Rounded.PersonAdd,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(HumdamSpacing.md))

            if (contacts.isEmpty()) {
                LiquidGlassEmptyState(
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.PersonAdd,
                    title = if (isUrdu) "ابھی کوئی ذاتی رابطہ محفوظ نہیں" else "No personal trusted contacts yet",
                    message = if (isUrdu) {
                        "کسی قریبی عزیز یا دوست کا نام اور نمبر شامل کریں تاکہ ضرورت کے وقت فوری ڈائلر یا میسج کھولا جا سکے۔"
                    } else {
                        "Add a trusted family member or friend for quick manual calling or messaging shortcuts."
                    },
                    inCard = true
                )
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    contacts.forEachIndexed { idx, contact ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        UrduSafeText(
                                            text = contact.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (contact.isPrimary) {
                                            Icon(
                                                Icons.Rounded.Star,
                                                contentDescription = if (isUrdu) "بنیادی رابطہ" else "Primary",
                                                tint = accentPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    if (contact.relationship.isNotBlank()) {
                                        UrduSafeText(
                                            text = contact.relationship,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = accentPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    LtrIsolated {
                                        Text(
                                            text = contact.phoneNumber,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    if (contact.notes.isNotBlank()) {
                                        UrduSafeText(
                                            text = contact.notes,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { openEditor(contact) }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = if (isUrdu) "ترمیم" else "Edit", tint = accentPrimary)
                                    }
                                    IconButton(onClick = { deleteTarget = contact }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = if (isUrdu) "حذف" else "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }

                            Spacer(Modifier.height(HumdamSpacing.sm))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                            ) {
                                LiquidGlassButton(
                                    text = if (isUrdu) "کال کریں" else "Call",
                                    onClick = {
                                        pendingAction = PendingContactAction(
                                            isSms = false,
                                            label = contact.name,
                                            phoneNumber = contact.phoneNumber
                                        )
                                    },
                                    accentPalette = accentPalette,
                                    icon = Icons.Rounded.Call,
                                    modifier = Modifier.weight(1f)
                                )
                                LiquidGlassOutlinedButton(
                                    text = if (isUrdu) "پیغام بھیجیں" else "Message",
                                    onClick = {
                                        pendingAction = PendingContactAction(
                                            isSms = true,
                                            label = contact.name,
                                            phoneNumber = contact.phoneNumber
                                        )
                                    },
                                    darkTheme = darkTheme,
                                    icon = Icons.Rounded.Sms,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (idx < contacts.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = HumdamSpacing.md),
                                color = if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder
                            )
                        }
                    }
                }
            }
        }

        // SECTION 2: CLEARLY SEPARATED OFFICIAL EMERGENCY SERVICES
        val emergencyRed = Color(0xFFDC2626)
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = emergencyRed)
                Column(modifier = Modifier.weight(1f)) {
                    UrduSafeText(
                        text = if (isUrdu) "سرکاری ہنگامی سروسز (ذاتی رابطوں سے الگ)" else "Official Emergency Services (Separate Public Helplines)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = emergencyRed
                    )
                    UrduSafeText(
                        text = if (isUrdu) {
                            "اگر آپ کو فوری طبی یا ہنگامی خطرے کا سامنا ہو تو نیچے دیے گئے سرکاری ہنگامی نمبرز پر خود رابطہ کریں۔"
                        } else {
                            "Public emergency helplines below are distinct from your personal contacts. Dial manually in an urgent crisis."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = HumdamSpacing.md),
                color = if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Phase2Analytics.OFFICIAL_EMERGENCY_SERVICES.forEachIndexed { idx, svc ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = HumdamSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            UrduSafeText(
                                text = if (isUrdu) "${svc.titleUr} (${svc.number})" else "${svc.titleEn} (${svc.number})",
                                fontWeight = FontWeight.Bold
                            )
                            UrduSafeText(
                                text = if (isUrdu) svc.descUr else svc.descEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LiquidGlassOutlinedButton(
                            text = svc.number,
                            onClick = {
                                pendingAction = PendingContactAction(
                                    isSms = false,
                                    label = if (isUrdu) svc.titleUr else svc.titleEn,
                                    phoneNumber = svc.number,
                                    isOfficialEmergency = true
                                )
                            },
                            darkTheme = darkTheme,
                            icon = Icons.Rounded.Call,
                            contentColor = emergencyRed,
                            maxLines = 1
                        )
                    }
                    if (idx < Phase2Analytics.OFFICIAL_EMERGENCY_SERVICES.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = HumdamSpacing.md),
                            color = if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(HumdamSpacing.navClearance))
    }

    if (showEditorDialog) {
        AlertDialog(
            onDismissRequest = { showEditorDialog = false },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = {
                UrduSafeText(
                    text = if (editingContact != null) {
                        if (isUrdu) "رابطہ تبدیل کریں" else "Edit Trusted Contact"
                    } else {
                        if (isUrdu) "نیا بااعتماد رابطہ" else "Add Trusted Contact"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    formError?.let { err ->
                        UrduSafeText(
                            text = err,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    LiquidGlassTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = if (isUrdu) "پورا نام *" else "Full Name *",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette
                    )
                    LiquidGlassTextField(
                        value = phoneDraft,
                        onValueChange = { phoneDraft = it },
                        label = if (isUrdu) "فون نمبر *" else "Phone Number *",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    LiquidGlassTextField(
                        value = relationDraft,
                        onValueChange = { relationDraft = it },
                        label = if (isUrdu) "رشتہ (مثلاً والدہ، بھائی، دوست)" else "Relationship (optional, e.g., Mother, Friend)",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette
                    )
                    LiquidGlassTextField(
                        value = notesDraft,
                        onValueChange = { notesDraft = it },
                        label = if (isUrdu) "اضافی نوٹ (اختیاری)" else "Notes (optional)",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        singleLine = false,
                        minLines = 2
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UrduSafeText(
                            text = if (isUrdu) "بنیادی سپورٹ رابطہ بنائیں" else "Mark as Primary Contact",
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = isPrimaryDraft,
                            onCheckedChange = { isPrimaryDraft = it },
                            colors = humdamSwitchColors(darkTheme, accentPalette)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = accentFillColor(accentPalette)),
                    onClick = {
                        val trimmedName = nameDraft.trim()
                        val trimmedPhone = phoneDraft.trim()
                        if (trimmedName.isEmpty()) {
                            formError = if (isUrdu) "براہ کرم نام درج کریں" else "Please enter a contact name."
                            return@Button
                        }
                        if (!Phase2Analytics.isValidTrustedPhone(trimmedPhone)) {
                            formError = if (isUrdu) "براہ کرم درست فون نمبر درج کریں" else "Please enter a valid phone number."
                            return@Button
                        }
                        val existing = editingContact
                        if (existing != null) {
                            onUpdateContact(
                                existing.copy(
                                    name = trimmedName,
                                    phoneNumber = trimmedPhone,
                                    relationship = relationDraft.trim(),
                                    notes = notesDraft.trim(),
                                    isPrimary = isPrimaryDraft
                                )
                            )
                            statusBanner = HumdamBannerTone.SUCCESS to if (isUrdu) "رابطہ اپ ڈیٹ ہو گیا۔" else "Trusted contact updated."
                        } else {
                            onSaveContact(
                                TrustedContactEntity(
                                    name = trimmedName,
                                    phoneNumber = trimmedPhone,
                                    relationship = relationDraft.trim(),
                                    notes = notesDraft.trim(),
                                    isPrimary = isPrimaryDraft
                                )
                            )
                            statusBanner = HumdamBannerTone.SUCCESS to if (isUrdu) "نیا بااعتماد رابطہ محفوظ ہو گیا۔" else "Trusted contact saved offline."
                        }
                        showEditorDialog = false
                    }
                ) {
                    UrduSafeText(if (isUrdu) "محفوظ" else "Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditorDialog = false }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }

    pendingAction?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = {
                UrduSafeText(
                    text = if (action.isSms) {
                        if (isUrdu) "میسج ایپ کھولیں؟" else "Open Messaging App?"
                    } else {
                        if (isUrdu) "فون ڈائلر کھولیں؟" else "Open Phone Dialer?"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                UrduSafeText(
                    text = if (isUrdu) {
                        "${action.label} (${action.phoneNumber}) کے لیے آپ کے فون کی ایپ کھولی جائے گی۔ ہمدم خودکار کال یا پیغام نہیں بھیجتا۔"
                    } else {
                        "This opens your device app for ${action.label} (${action.phoneNumber}). Humdam never places calls or sends SMS automatically."
                    }
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = accentFillColor(accentPalette)),
                    onClick = {
                        val copy = action
                        pendingAction = null
                        launchConfirmedDialOrSms(copy)
                    }
                ) {
                    UrduSafeText(if (isUrdu) "جاری رکھیں" else "Continue", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }

    deleteTarget?.let { victim ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "رابطہ حذف کریں؟" else "Delete Trusted Contact?", fontWeight = FontWeight.Bold) },
            text = { UrduSafeText("${victim.name} (${victim.phoneNumber})") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteContact(victim)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    UrduSafeText(if (isUrdu) "حذف کریں" else "Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }
}
