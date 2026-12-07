package com.custom.sangamreels.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class SangamUserProfileData(
    val displayName: String = "Budhram Munda",
    val secondName: String = "Sangam Creator",
    val loginId: String = "",
    val channelName: String = "Sangam Official Channel",
    val channelDescription: String = "All-in-one creator & community space",
    val category: String = "Creator",
    val belongsTo: String = "Village / Gaon",
    val location: String = "Korba, Chhattisgarh",
    val education: String = "ICTSM (A+)",
    val dob: String = "01/01/2004",
    val email: String = "",
    val phone: String = "",
    val ytEnabled: Boolean = true,
    val igEnabled: Boolean = true,
    val fbEnabled: Boolean = true
)

@Composable
fun SangamProfileEditorSheet(
    initialData: SangamUserProfileData,
    onSaveProfile: (SangamUserProfileData) -> Unit,
    onClose: () -> Unit
) {
    var displayName by remember { mutableStateOf(initialData.displayName) }
    var secondName by remember { mutableStateOf(initialData.secondName) }
    var loginId by remember { mutableStateOf(initialData.loginId) }
    var otpCode by remember { mutableStateOf("") }
    var otpVerified by remember { mutableStateOf(true) }
    var channelName by remember { mutableStateOf(initialData.channelName) }
    var channelDesc by remember { mutableStateOf(initialData.channelDescription) }
    var category by remember { mutableStateOf(initialData.category) }
    var belongsTo by remember { mutableStateOf(initialData.belongsTo) }
    var location by remember { mutableStateOf(initialData.location) }
    var education by remember { mutableStateOf(initialData.education) }
    var dob by remember { mutableStateOf(initialData.dob) }
    var email by remember { mutableStateOf(initialData.email) }
    var phone by remember { mutableStateOf(initialData.phone) }
    var ytOn by remember { mutableStateOf(initialData.ytEnabled) }
    var igOn by remember { mutableStateOf(initialData.igEnabled) }
    var fbOn by remember { mutableStateOf(initialData.fbEnabled) }
    var statusMsg by remember { mutableStateOf("Sabhi fields apne hisaab se badal sakte hain.") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Edit Profile, Login ID & Platform Customizer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(statusMsg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)

        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Naam & Channel", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Apna Naam") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = secondName, onValueChange = { secondName = it }, label = { Text("Dusra Naam / Nickname") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = channelName, onValueChange = { channelName = it }, label = { Text("Channel Ka Naam") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = channelDesc, onValueChange = { channelDesc = it }, label = { Text("Channel Description") }, modifier = Modifier.fillMaxWidth())
            }
        }

        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Login ID Edit (OTP Check)", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = loginId,
                    onValueChange = { loginId = it; otpVerified = false },
                    label = { Text("Login ID (Mobile / Gmail)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(value = otpCode, onValueChange = { otpCode = it }, label = { Text("OTP (482910)") }, singleLine = true, modifier = Modifier.weight(1f))
                    Button(onClick = {
                        if (otpCode.trim() == "482910" || loginId == initialData.loginId) {
                            otpVerified = true
                            statusMsg = "Login ID verify ho gayi."
                        } else {
                            otpVerified = false
                            statusMsg = "Sahi OTP (482910) dalein."
                        }
                    }) { Text("Verify") }
                }
            }
        }

        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Category, Gaon/Town, Location & Education", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Village / Gaon", "Town / City").forEach { placeType ->
                        FilterChip(selected = belongsTo == placeType, onClick = { belongsTo = placeType }, label = { Text(placeType) })
                    }
                }
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location / Gaon-Shahar") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = education, onValueChange = { education = it }, label = { Text("Padhai-Likhai (Education)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Date of Birth") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Settings: YouTube / Instagram / Facebook Open & Customize", fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("YouTube Style Option")
                    Switch(checked = ytOn, onCheckedChange = { ytOn = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Instagram Style Option")
                    Switch(checked = igOn, onCheckedChange = { igOn = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Facebook Style Option")
                    Switch(checked = fbOn, onCheckedChange = { fbOn = it })
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f)) { Text("Back") }
            Button(
                onClick = {
                    if (loginId != initialData.loginId && !otpVerified) {
                        statusMsg = "Nayi Login ID ke liye OTP verify karein."
                    } else {
                        onSaveProfile(
                            SangamUserProfileData(
                                displayName = displayName.trim(),
                                secondName = secondName.trim(),
                                loginId = loginId.trim(),
                                channelName = channelName.trim(),
                                channelDescription = channelDesc.trim(),
                                category = category.trim(),
                                belongsTo = belongsTo,
                                location = location.trim(),
                                education = education.trim(),
                                dob = dob.trim(),
                                email = email.trim(),
                                phone = phone.trim(),
                                ytEnabled = ytOn,
                                igEnabled = igOn,
                                fbEnabled = fbOn
                            )
                        )
                        onClose()
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Save Changes") }
        }
    }
}
