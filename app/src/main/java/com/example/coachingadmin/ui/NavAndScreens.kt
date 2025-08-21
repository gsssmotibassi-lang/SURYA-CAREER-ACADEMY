package com.example.coachingadmin.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.coachingadmin.vm.DashboardViewModel
import com.example.coachingadmin.vm.StudentsViewModel
import com.example.coachingadmin.vm.BatchesViewModel

sealed class Screen(val route: String, val title: String, val icon: @Composable () -> Unit) {
    data object Login: Screen("login","Login", { Icon(Icons.Default.Lock, contentDescription = null) })
    data object Dashboard: Screen("dashboard","Dashboard", { Icon(Icons.Default.Dashboard, contentDescription = null) })
    data object Students: Screen("students","Students", { Icon(Icons.Default.Group, contentDescription = null) })
    data object Batches: Screen("batches","Batches", { Icon(Icons.Default.Class_, contentDescription = null) })
    data object Fees: Screen("fees","Fees", { Icon(Icons.Default.Payments, contentDescription = null) })
    data object Reports: Screen("reports","Reports", { Icon(Icons.Default.Assessment, contentDescription = null) })
    data object Settings: Screen("settings","Settings", { Icon(Icons.Default.Settings, contentDescription = null) })
}

@Composable
fun AdminAppRoot() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Screen.Login.route) {
        composable(Screen.Login.route) { LoginScreen(onLogin = { nav.navigate(Screen.Dashboard.route) { popUpTo(Screen.Login.route) { inclusive = true } } }) }
        composable(Screen.Dashboard.route) { ScaffoldWithNav(nav, Screen.Dashboard) { DashboardScreen() } }
        composable(Screen.Students.route) { ScaffoldWithNav(nav, Screen.Students) { StudentsScreen() } }
        composable(Screen.Batches.route) { ScaffoldWithNav(nav, Screen.Batches) { BatchesScreen() } }
        composable(Screen.Fees.route) { ScaffoldWithNav(nav, Screen.Fees) { FeesScreen() } }
        composable(Screen.Reports.route) { ScaffoldWithNav(nav, Screen.Reports) { ReportsScreen() } }
        composable(Screen.Settings.route) { ScaffoldWithNav(nav, Screen.Settings) { SettingsScreen() } }
    }
}

@Composable
fun ScaffoldWithNav(nav: NavHostController, current: Screen, content: @Composable () -> Unit) {
    val items = listOf(Screen.Dashboard, Screen.Students, Screen.Batches, Screen.Fees, Screen.Reports, Screen.Settings)
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(current.title) })
        },
        bottomBar = {
            NavigationBar {
                items.forEach { screen ->
                    NavigationBarItem(
                        selected = current.route == screen.route,
                        onClick = { nav.navigate(screen.route) { launchSingleTop = true } },
                        icon = { screen.icon() },
                        label = { Text(screen.title) }
                    )
                }
            }
        }
    ) { inner ->
        Box(Modifier.padding(inner)) {
            content()
        }
    }
}

@Composable
fun LoginScreen(onLogin: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(Modifier.padding(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Admin Login", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") })
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                Button(onClick = onLogin, modifier = Modifier.fillMaxWidth()) { Text("Login") }
                Text("Tip: This demo skips real auth. Plug in Firebase/Auth later.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun DashboardScreen(vm: DashboardViewModel = DashboardViewModel()) {
    val stats = vm.stats
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Overview", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Students", stats.students.toString(), Icons.Default.Group)
                StatCard("Teachers", stats.teachers.toString(), Icons.Default.Person)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Batches", stats.batches.toString(), Icons.Default.Class_)
                StatCard("Fees Collected", "₹${stats.feesCollected}", Icons.Default.Payments)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Fees Due", "₹${stats.feesDue}", Icons.Default.Warning)
                StatCard("Low Attendance", stats.lowAttendanceCount.toString(), Icons.Default.Report)
            }
        }
        item { Divider() }
        item { Text("Quick Actions", style = MaterialTheme.typography.titleMedium) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AssistChip(onClick = { /* TODO */ }, label = { Text("Add Student") }, leadingIcon = { Icon(Icons.Default.PersonAdd, null) })
                AssistChip(onClick = { /* TODO */ }, label = { Text("Create Batch") }, leadingIcon = { Icon(Icons.Default.AddCircle, null) })
                AssistChip(onClick = { /* TODO */ }, label = { Text("Collect Fee") }, leadingIcon = { Icon(Icons.Default.CurrencyRupee, null) })
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(modifier = Modifier.weight(1f)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null)
                Text(title, style = MaterialTheme.typography.titleSmall)
            }
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun StudentsScreen(vm: StudentsViewModel = StudentsViewModel()) {
    val list = vm.students
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(list) { s ->
            Card {
                Column(Modifier.padding(12.dp)) {
                    Text(s.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Phone: ${s.phone}")
                    Text("Batch: ${s.batchId} • Attendance: ${s.attendancePercent}%")
                    Text("Fees: Paid ₹${s.feesPaid} • Due ₹${s.feesDue}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { /* TODO edit */ }) { Text("Edit") }
                        TextButton(onClick = { /* TODO collect fee */ }) { Text("Collect Fee") }
                        TextButton(onClick = { /* TODO message */ }) { Text("Message") }
                    }
                }
            }
        }
    }
}

@Composable
fun BatchesScreen(vm: BatchesViewModel = BatchesViewModel()) {
    val batches = vm.batches
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(batches) { b ->
            Card {
                Column(Modifier.padding(12.dp)) {
                    Text(b.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("${b.subject} • ${b.time}")
                    Text("Teacher: ${b.teacherId} • Capacity: ${b.capacity}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { /* TODO schedule */ }) { Text("Schedule") }
                        TextButton(onClick = { /* TODO attendance */ }) { Text("Attendance") }
                    }
                }
            }
        }
    }
}

@Composable
fun FeesScreen() {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Fees", style = MaterialTheme.typography.headlineSmall) }
        item { Text("This is a demo. Integrate Razorpay/UPI and PDF receipts here.") }
    }
}

@Composable
fun ReportsScreen() {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Reports & Analytics", style = MaterialTheme.typography.headlineSmall) }
        item { Text("Add charts like monthly income, due breakdown, attendance trends.") }
    }
}

@Composable
fun SettingsScreen() {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Settings", style = MaterialTheme.typography.headlineSmall) }
        item { Text("Institute Details, Roles/Permissions, Notification templates.") }
    }
}