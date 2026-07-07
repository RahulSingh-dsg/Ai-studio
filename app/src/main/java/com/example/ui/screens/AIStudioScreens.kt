package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.database.ClonedVoice
import com.example.data.database.ProjectItem
import com.example.data.database.SavedPrompt
import com.example.ui.viewmodel.AIStudioViewModel
import com.example.ui.viewmodel.ChatMessage
import com.example.ui.viewmodel.UserProfile
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

// --- Premium Glassmorphism Theme Color Tokens ---
val ObsidianDark = Color(0xFF0F0E17)
val DeepViolet = Color(0xFF1E1B2F)
val NeonPurple = Color(0xFF9E00FF)
val ElectricCyan = Color(0xFF00F6FF)
val RadiantPink = Color(0xFFFF007A)
val CardGlassBg = Color(0x1BFFFFFF)
val BorderGlass = Color(0x33FFFFFF)
val TextLight = Color(0xFFF1F1F1)
val TextGray = Color(0xFFA0A0C0)

// --- Shared Glassmorphism Modifier ---
@Composable
fun Modifier.glassCard(): Modifier {
    return this
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    CardGlassBg,
                    Color(0x0AFFFFFF)
                )
            ),
            shape = RoundedCornerShape(16.dp)
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    BorderGlass,
                    Color(0x05FFFFFF)
                )
            ),
            shape = RoundedCornerShape(16.dp)
        )
        .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp), clip = false)
}

// --- Main App Entry Layout with Responsive Sidebar & Bottom Navigation ---
@Composable
fun AIStudioAppContent(viewModel: AIStudioViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val availableCredits by viewModel.availableCredits.collectAsState()
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Edge-to-edge support with custom Canvas gradient background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDark)
            .drawBehind {
                // Subtle glowing background spots
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x159E00FF), Color(0x00000000)),
                        radius = size.width * 0.8f
                    ),
                    center = Offset(size.width * 0.8f, size.height * 0.2f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1200F6FF), Color(0x00000000)),
                        radius = size.width * 0.8f
                    ),
                    center = Offset(size.width * 0.1f, size.height * 0.8f)
                )
            }
    ) {
        if (!userProfile.isLoggedIn) {
            AuthScreen(viewModel = viewModel)
        } else {
            // Adaptive Responsive Layout
            BoxWithConstraints {
                val isWideScreen = maxWidth > 600.dp
                
                Row(modifier = Modifier.fillMaxSize()) {
                    // Responsive Sidebar Navigation for Tablets / Landscape Mode
                    if (isWideScreen) {
                        Column(
                            modifier = Modifier
                                .width(240.dp)
                                .fillMaxHeight()
                                .background(Color(0xFF07060A))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "AI Studio Pro",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan,
                                modifier = Modifier.padding(bottom = 24.dp)
                            )
                            
                            // Navigation Buttons in Sidebar
                            NavigationItemsList().forEach { item ->
                                NavigationSidebarItem(
                                    item = item,
                                    isSelected = currentScreen == item.route,
                                    onClick = { viewModel.navigateTo(item.route) }
                                )
                            }
                            
                            Spacer(modifier = Modifier.weight(1f))
                            
                            // Simple User Info inside Sidebar
                            UserSidebarProfile(userProfile, availableCredits, onLogout = { viewModel.logoutUser() })
                        }
                        VerticalDivider(color = BorderGlass, modifier = Modifier.fillMaxHeight().width(1.dp))
                    }

                    // Main View Content Pane
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .navigationBarsPadding()
                            .statusBarsPadding()
                    ) {
                        Scaffold(
                            containerColor = Color.Transparent,
                            bottomBar = {
                                if (!isWideScreen) {
                                    // Clean Bottom Navigation Bar for Mobile Phones
                                    Column {
                                        HorizontalDivider(color = BorderGlass, thickness = 1.dp)
                                        NavigationBar(
                                            containerColor = Color(0xDF07060A),
                                            tonalElevation = 8.dp
                                        ) {
                                            val barItems = NavigationItemsList().take(5) // Limit items for clean bottom bar
                                            barItems.forEach { item ->
                                                val selected = currentScreen == item.route
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { viewModel.navigateTo(item.route) },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                                                            contentDescription = item.label,
                                                            tint = if (selected) ElectricCyan else TextGray
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = item.label,
                                                            fontSize = 10.sp,
                                                            color = if (selected) ElectricCyan else TextGray
                                                        )
                                                    },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        indicatorColor = Color(0x3300F6FF)
                                                    )
                                                )
                                            }
                                            // "More" navigation trigger
                                            val moreSelected = currentScreen in listOf("avatar", "video_gen", "admin", "profile", "subscription")
                                            NavigationBarItem(
                                                selected = moreSelected,
                                                onClick = { viewModel.navigateTo("profile") },
                                                icon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Menu,
                                                        contentDescription = "More",
                                                        tint = if (moreSelected) ElectricCyan else TextGray
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = "More",
                                                        fontSize = 10.sp,
                                                        color = if (moreSelected) ElectricCyan else TextGray
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        ) { paddingValues ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(paddingValues)
                            ) {
                                AnimatedContent(
                                    targetState = currentScreen,
                                    transitionSpec = {
                                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                                    },
                                    label = "screenTransition"
                                ) { screen ->
                                    when (screen) {
                                        "dashboard" -> DashboardScreen(viewModel)
                                        "chat_assistant" -> ChatAssistantScreen(viewModel)
                                        "image_gen" -> ImageGeneratorScreen(viewModel)
                                        "voice_studio" -> VoiceStudioScreen(viewModel)
                                        "video_gen" -> VideoGeneratorScreen(viewModel)
                                        "avatar" -> TalkingAvatarScreen(viewModel)
                                        "prompt_library" -> PromptLibraryScreen(viewModel)
                                        "subscription" -> SubscriptionScreen(viewModel)
                                        "admin" -> AdminPanelScreen(viewModel)
                                        "profile" -> ProfileScreen(viewModel)
                                        else -> DashboardScreen(viewModel)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Navigation Metadata ---
data class NavigationItem(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

fun NavigationItemsList() = listOf(
    NavigationItem("dashboard", "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavigationItem("chat_assistant", "AI Chat", Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat),
    NavigationItem("image_gen", "AI Image", Icons.Filled.Image, Icons.Outlined.Image),
    NavigationItem("voice_studio", "AI Voice", Icons.Filled.SettingsVoice, Icons.Outlined.SettingsVoice),
    NavigationItem("prompt_library", "Library", Icons.Filled.FolderSpecial, Icons.Outlined.FolderSpecial),
    NavigationItem("avatar", "AI Avatar", Icons.Filled.Face, Icons.Outlined.Face),
    NavigationItem("video_gen", "AI Video", Icons.Filled.MovieCreation, Icons.Outlined.MovieCreation),
    NavigationItem("admin", "Admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings),
    NavigationItem("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun NavigationSidebarItem(item: NavigationItem, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) Color(0x2200F6FF) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isSelected) item.activeIcon else item.inactiveIcon,
            contentDescription = item.label,
            tint = if (isSelected) ElectricCyan else TextGray,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = item.label,
            color = if (isSelected) TextLight else TextGray,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
fun UserSidebarProfile(profile: UserProfile, credits: Int, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard()
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(NeonPurple, RadiantPink))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = profile.name.take(1),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = profile.name,
                    color = TextLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${profile.plan} Plan",
                    color = ElectricCyan,
                    fontSize = 11.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$credits Credits",
                color = TextLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(
                onClick = onLogout,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = "Logout",
                    tint = RadiantPink,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ==========================================
// 1. DASHBOARD SCREEN
// ==========================================
@Composable
fun DashboardScreen(viewModel: AIStudioViewModel) {
    val projects by viewModel.projects.collectAsState()
    val availableCredits by viewModel.availableCredits.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Hero SaaS Greeting Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard()
                    .drawBehind {
                        // Futuristic visual decoration lines on card
                        val p = Path()
                        p.moveTo(0f, size.height * 0.7f)
                        p.cubicTo(
                            size.width * 0.3f, size.height * 0.5f,
                            size.width * 0.6f, size.height * 0.9f,
                            size.width, size.height * 0.6f
                        )
                        drawPath(p, color = Color(0x1100F6FF), style = Stroke(width = 4f))
                    }
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        text = "WELCOME TO THE FUTURE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = ElectricCyan,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Welcome back, ${userProfile.name}!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Unleash extreme premium multi-modal generation. Create breathtaking graphics, voices, clone samples, and cinematic videos from a single AI command console.",
                        fontSize = 13.sp,
                        color = TextGray,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Stats Row (Credits & Plan Overview)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f).glassCard().padding(16.dp)) {
                    Column {
                        Icon(Icons.Filled.AccountBalanceWallet, "Credits", tint = ElectricCyan)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("AVAILABLE CREDITS", fontSize = 10.sp, color = TextGray)
                        Text("$availableCredits", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .glassCard()
                        .clickable { viewModel.navigateTo("subscription") }
                        .padding(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.WorkspacePremium, "Premium", tint = RadiantPink)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ChevronRight, "More", tint = TextGray, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("CURRENT PLAN", fontSize = 10.sp, color = TextGray)
                        Text("${userProfile.plan} Tier", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Quick Actions Grid
        item {
            Column {
                Text(
                    text = "Quick Creation Studios",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "AI Chat",
                        subtitle = "Write script & generate prompt",
                        icon = Icons.AutoMirrored.Filled.Chat,
                        color = NeonPurple,
                        onClick = { viewModel.navigateTo("chat_assistant") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = "AI Image",
                        subtitle = "Breathtaking 4K designs",
                        icon = Icons.Filled.Brush,
                        color = ElectricCyan,
                        onClick = { viewModel.navigateTo("image_gen") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "Speech Synthesis",
                        subtitle = "100+ natural voices",
                        icon = Icons.Filled.RecordVoiceOver,
                        color = RadiantPink,
                        onClick = { viewModel.navigateTo("voice_studio") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = "Talking Avatar",
                        subtitle = "Animate talking face",
                        icon = Icons.Filled.MovieFilter,
                        color = Color.Yellow,
                        onClick = { viewModel.navigateTo("avatar") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Project Works Showcase
        item {
            Text(
                text = "Your Projects Workspace",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        if (projects.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.FolderOpen,
                            contentDescription = "Empty",
                            tint = TextGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Projects Yet",
                            color = TextLight,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Generate custom speech, avatars, images, or videos, and they'll instantly save offline in your secured workspace database.",
                            color = TextGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(projects) { project ->
                ProjectItemCard(
                    project = project,
                    onToggleFavorite = { viewModel.toggleProjectFavorite(project) },
                    onDelete = { viewModel.deleteProject(project.id) },
                    onDownload = { Toast.makeText(context, "Downloading raw output artifact as MP4/MP3/WAV", Toast.LENGTH_SHORT).show() }
                )
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .glassCard()
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = subtitle, fontSize = 11.sp, color = TextGray)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProjectItemCard(
    project: ProjectItem,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onDownload: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .glassCard()
            .combinedClickable(
                onClick = { isExpanded = !isExpanded },
                onLongClick = onToggleFavorite
            )
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val icon = when (project.type) {
                "IMAGE" -> Icons.Default.Image
                "VIDEO" -> Icons.Default.MovieCreation
                "AUDIO" -> Icons.Default.VolumeUp
                "AVATAR" -> Icons.Default.Face
                else -> Icons.Default.InsertDriveFile
            }
            val color = when (project.type) {
                "IMAGE" -> ElectricCyan
                "VIDEO" -> NeonPurple
                "AUDIO" -> RadiantPink
                "AVATAR" -> Color.Yellow
                else -> TextGray
            }
            
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = project.type, tint = color, modifier = Modifier.size(20.dp))
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = project.type,
                    color = color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (project.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (project.isFavorite) RadiantPink else TextGray
                )
            }
            
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
            }
        }
        
        // Collapsible Content details with custom playback simulation or image loading
        if (isExpanded) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Prompt: ${project.prompt}",
                fontSize = 12.sp,
                color = TextLight,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Config: ${project.details}",
                fontSize = 11.sp,
                color = TextGray
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            // Render actual Image preview if type is IMAGE, or custom simulator UI
            if (project.type == "IMAGE") {
                AsyncImage(
                    model = project.resultUrl,
                    contentDescription = "Generated Image Output",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(12.dp))
            } else if (project.type == "AUDIO") {
                // Audio Waveform Simulator
                AudioWaveformSim()
                Spacer(modifier = Modifier.height(12.dp))
            } else if (project.type == "VIDEO") {
                // Video Timeline Simulator
                VideoPlayerSim()
                Spacer(modifier = Modifier.height(12.dp))
            } else if (project.type == "AVATAR") {
                // Face Avatar Talking preview
                TalkingAvatarSim()
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            Button(
                onClick = onDownload,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0x3300F6FF)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Download, "Download", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export High Quality File", color = ElectricCyan, fontSize = 12.sp)
            }
        }
    }
}

// ==========================================
// 2. AI CHAT ASSISTANT SCREEN (WITH REAL GEMINI REST API)
// ==========================================
@Composable
fun ChatAssistantScreen(viewModel: AIStudioViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Auto-scroll to bottom of conversation
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Chat Header with Action Tools
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = "AI Creative Core", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(ElectricCyan))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Gemini 3.5 Flash Active", fontSize = 11.sp, color = ElectricCyan)
                }
            }
            Row {
                IconButton(onClick = { viewModel.clearChat() }) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Clear Chat", tint = TextGray)
                }
                // Custom quick tool prompts
                IconButton(
                    onClick = {
                        inputText = "Generate a hyper-detailed cinematic prompt for a Text-to-Image AI showing "
                    }
                ) {
                    Icon(imageVector = Icons.Default.Brush, contentDescription = "Image Template", tint = ElectricCyan)
                }
                IconButton(
                    onClick = {
                        inputText = "Create a professional script for a 30-second Text-to-Speech video advertising "
                    }
                ) {
                    Icon(imageVector = Icons.Default.MovieFilter, contentDescription = "Script Template", tint = NeonPurple)
                }
            }
        }

        // Messages Box
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val isUser = msg.sender == "user"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .background(
                                brush = if (isUser) {
                                    Brush.linearGradient(listOf(NeonPurple, RadiantPink))
                                } else {
                                    Brush.verticalGradient(listOf(CardGlassBg, Color(0x0AFFFFFF)))
                                },
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 0.dp,
                                    bottomEnd = if (isUser) 0.dp else 16.dp
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = if (isUser) Color.Transparent else BorderGlass,
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 0.dp,
                                    bottomEnd = if (isUser) 0.dp else 16.dp
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Text(
                            text = if (isUser) "You" else "AI Assistant",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isUser) Color.White else ElectricCyan,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        SelectionContainer {
                            Text(
                                text = msg.text,
                                fontSize = 14.sp,
                                color = Color.White,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
            if (isChatLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = ElectricCyan,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = "Gemini is generating...", color = TextGray, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input Console Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glassCard()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Command AI or describe ideas...", color = TextGray, fontSize = 14.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input"),
                maxLines = 4
            )
            
            // Dynamic Prompt Enhancer Action Button
            IconButton(
                onClick = {
                    if (inputText.trim().isEmpty()) return@IconButton
                    Toast.makeText(context, "Enhancing prompt with Gemini...", Toast.LENGTH_SHORT).show()
                    viewModel.enhancePrompt(inputText) { enhancedText ->
                        inputText = enhancedText
                    }
                }
            ) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Enhance Prompt", tint = ElectricCyan)
            }
            
            IconButton(
                onClick = {
                    if (inputText.trim().isNotEmpty()) {
                        viewModel.sendChatMessage(inputText)
                        inputText = ""
                    }
                },
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(NeonPurple, RadiantPink)))
                    .testTag("send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ==========================================
// 3. TEXT TO SPEECH (TTS) SCREEN
// ==========================================
@Composable
fun VoiceStudioScreen(viewModel: AIStudioViewModel) {
    var textInput by remember { mutableStateOf("") }
    var voiceName by remember { mutableStateOf("Scarlett (Warm)") }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var pitch by remember { mutableFloatStateOf(1.0f) }
    var language by remember { mutableStateOf("English (US)") }
    var emotion by remember { mutableStateOf("Professional") }
    
    val isTtsGenerating by viewModel.isTtsGenerating.collectAsState()
    val clonedVoices by viewModel.clonedVoices.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("AI Voice Synthesis Studio", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Generate human-realistic speech synthesis in seconds.", fontSize = 12.sp, color = TextGray)
        }

        // Script input card
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Voice Script text", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Type here your text to translate into realistic AI speech...", color = TextGray, fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0EFFFFFF),
                        unfocusedContainerColor = Color(0x05FFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(
                        onClick = {
                            viewModel.enhancePrompt(textInput) { enhanced -> textInput = enhanced }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x229E00FF))
                    ) {
                        Icon(Icons.Default.AutoAwesome, "Enhance Script", tint = NeonPurple, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Polish script with AI", fontSize = 11.sp, color = TextLight)
                    }
                }
            }
        }

        // Voice and language settings
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Synthesizer Parameters", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(14.dp))

                // Voice selection
                Text("Select Speaker Model", fontSize = 12.sp, color = TextGray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val defaultSpeakers = listOf("Scarlett (Warm)", "Liam (Deep)", "Aria (Friendly)", "Marcus (Narrator)")
                    val allSpeakers = defaultSpeakers + clonedVoices.map { it.name }
                    
                    allSpeakers.forEach { speaker ->
                        val selected = voiceName == speaker
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) NeonPurple else Color(0x15FFFFFF))
                                .border(width = 1.dp, color = if (selected) ElectricCyan else BorderGlass, shape = RoundedCornerShape(8.dp))
                                .clickable { voiceName = speaker }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(text = speaker, color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Language selection
                Text("Language", fontSize = 12.sp, color = TextGray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("English (US)", "English (UK)", "Hindi", "Spanish", "French", "German", "Japanese").forEach { lang ->
                        val selected = language == lang
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) RadiantPink else Color(0x15FFFFFF))
                                .border(width = 1.dp, color = BorderGlass, shape = RoundedCornerShape(8.dp))
                                .clickable { language = lang }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = lang, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Emotion profile selection
                Text("Emotion Profile", fontSize = 12.sp, color = TextGray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Professional", "Cheerfully Bright", "Deep & Serious", "Excited", "Sad", "Wisely Calm").forEach { emot ->
                        val selected = emotion == emot
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) ElectricCyan else Color(0x15FFFFFF))
                                .border(width = 1.dp, color = BorderGlass, shape = RoundedCornerShape(8.dp))
                                .clickable { emotion = emot }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = emot, color = if (selected) Color.Black else Color.White, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Speed slider
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Speech Speed: ${speed}x", fontSize = 12.sp, color = TextLight)
                    Text("0.5x - 2.0x", fontSize = 11.sp, color = TextGray)
                }
                Slider(
                    value = speed,
                    onValueChange = { speed = it },
                    valueRange = 0.5f..2.0f,
                    colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
                )

                // Pitch slider
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Speech Pitch: ${pitch}x", fontSize = 12.sp, color = TextLight)
                    Text("0.5x - 1.5x", fontSize = 11.sp, color = TextGray)
                }
                Slider(
                    value = pitch,
                    onValueChange = { pitch = it },
                    valueRange = 0.5f..1.5f,
                    colors = SliderDefaults.colors(thumbColor = RadiantPink, activeTrackColor = RadiantPink)
                )
            }
        }

        // Voice Cloning Shortcut inside Audio synthesis screen
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Voice Cloning Lab", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Create custom AI clones using short microphone samples.", fontSize = 11.sp, color = TextGray)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.navigateTo("profile") }, // Guide to cloning lab / Profile
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x2200F6FF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Mic, "Mic", tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enter Cloning Lab", color = ElectricCyan)
                }
            }
        }

        // Action generate button
        item {
            Button(
                onClick = {
                    if (textInput.trim().isNotEmpty()) {
                        viewModel.generateSpeech(textInput, voiceName, speed, pitch, language, emotion)
                    } else {
                        Toast.makeText(context, "Please enter script text first", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(12.dp),
                enabled = !isTtsGenerating
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(NeonPurple, RadiantPink)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isTtsGenerating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SettingsVoice, "Generate", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate AI Voiceover", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. TEXT TO IMAGE SCREEN
// ==========================================
@Composable
fun ImageGeneratorScreen(viewModel: AIStudioViewModel) {
    var promptInput by remember { mutableStateOf("") }
    var negativePrompt by remember { mutableStateOf("") }
    var stylePreset by remember { mutableStateOf("Cinematic") }
    var aspectRatio by remember { mutableStateOf("16:9") }
    var enhanceEnabled by remember { mutableStateOf(true) }

    val isImageGenerating by viewModel.isImageGenerating.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("AI High Fidelity Studio", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Generate beautiful artwork, illustrations, and 4K photorealistic designs.", fontSize = 12.sp, color = TextGray)
        }

        // Image Prompt input
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Creative Prompt", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = promptInput,
                    onValueChange = { promptInput = it },
                    placeholder = { Text("E.g. A gorgeous cyberpunk landscape with neon signs, floating holographic turtles, highly detailed...", color = TextGray, fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0EFFFFFF),
                        unfocusedContainerColor = Color(0x05FFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Negative Prompt", fontSize = 11.sp, color = TextGray)
                    Button(
                        onClick = {
                            viewModel.enhancePrompt(promptInput) { enhanced -> promptInput = enhanced }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x3300F6FF)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, "Enhance", tint = ElectricCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AI Enhance", fontSize = 10.sp, color = ElectricCyan)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                TextField(
                    value = negativePrompt,
                    onValueChange = { negativePrompt = it },
                    placeholder = { Text("E.g. ugly, blurry, deformed limbs, low quality...", color = TextGray, fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0AFFFFFF),
                        unfocusedContainerColor = Color(0x04FFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }
        }

        // Style Preset selection with gorgeous gradients
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Rendering Styles", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Realistic", "Anime", "3D", "Cinematic", "Fantasy", "Cartoon").forEach { style ->
                        val selected = stylePreset == style
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) ElectricCyan else Color(0x15FFFFFF))
                                .border(width = 1.dp, color = BorderGlass, shape = RoundedCornerShape(8.dp))
                                .clickable { stylePreset = style }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = style,
                                color = if (selected) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Aspect ratio options
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Aspect Ratio", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val ratios = listOf(
                        "1:1" to "Square",
                        "9:16" to "Stories",
                        "16:9" to "Cinema",
                        "3:4" to "Portrait"
                    )
                    ratios.forEach { (ratio, desc) ->
                        val selected = aspectRatio == ratio
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0x2200F6FF) else Color(0x0AFFFFFF))
                                .border(
                                    width = 1.dp,
                                    color = if (selected) ElectricCyan else BorderGlass,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { aspectRatio = ratio }
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(ratio, fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                                Text(desc, fontSize = 9.sp, color = TextGray)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("HD Super resolution Upscale", fontSize = 13.sp, color = Color.White)
                        Text("Double output quality using AI enhancement", fontSize = 11.sp, color = TextGray)
                    }
                    Switch(
                        checked = enhanceEnabled,
                        onCheckedChange = { enhanceEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyan, checkedTrackColor = Color(0x3300F6FF))
                    )
                }
            }
        }

        // Generate action button
        item {
            Button(
                onClick = {
                    if (promptInput.trim().isNotEmpty()) {
                        viewModel.generateImage(promptInput, stylePreset, aspectRatio, negativePrompt)
                    } else {
                        Toast.makeText(context, "Please write image prompt first", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(12.dp),
                enabled = !isImageGenerating
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(NeonPurple, RadiantPink)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isImageGenerating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Brush, "Generate Image", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Render Art Work", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. TEXT TO VIDEO & 6. MOTION CONTROL SCREEN
// ==========================================
@Composable
fun VideoGeneratorScreen(viewModel: AIStudioViewModel) {
    var videoPrompt by remember { mutableStateOf("") }
    var duration by remember { mutableIntStateOf(10) }
    var cameraControl by remember { mutableStateOf("Pan Right") }
    var musicOption by remember { mutableStateOf("Ambient Cyberpunk") }
    var subtitlesEnabled by remember { mutableStateOf(true) }

    val isVideoGenerating by viewModel.isVideoGenerating.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("AI Cinematic Video Studio", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Generate full high definition video timelines and direct camera motions.", fontSize = 12.sp, color = TextGray)
        }

        // Prompt input
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Video Scene Description", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = videoPrompt,
                    onValueChange = { videoPrompt = it },
                    placeholder = { Text("A red sports car speeding through a glowing desert canyon, drone tracking shot, neon reflections...", color = TextGray, fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0EFFFFFF),
                        unfocusedContainerColor = Color(0x05FFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }
        }

        // Motion direct panel
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Camera Direction & Motion Control", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val motions = listOf("Pan Right", "Pan Left", "Zoom In", "Zoom Out", "Dolly", "Orbit")
                    motions.chunked(3).forEach { row ->
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { mot ->
                                val selected = cameraControl == mot
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) NeonPurple else Color(0x10FFFFFF))
                                        .border(width = 1.dp, color = BorderGlass, shape = RoundedCornerShape(8.dp))
                                        .clickable { cameraControl = mot }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(mot, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(14.dp))
                
                // Direct Simulation Pad
                Text("Virtual Directing Pad (Manual Camera offset)", fontSize = 11.sp, color = TextGray)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF07060A))
                        .border(1.dp, BorderGlass),
                    contentAlignment = Alignment.Center
                ) {
                    // Manual control buttons simulator
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { cameraControl = "Dolly In" }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.ArrowDropUp, "Up", tint = ElectricCyan)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { cameraControl = "Pan Left" }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.ArrowLeft, "Left", tint = ElectricCyan)
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(NeonPurple, RadiantPink))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Videocam, "Cam", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { cameraControl = "Pan Right" }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.ArrowRight, "Right", tint = ElectricCyan)
                            }
                        }
                        IconButton(onClick = { cameraControl = "Dolly Out" }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.ArrowDropDown, "Down", tint = ElectricCyan)
                        }
                    }
                }
            }
        }

        // Timeline duration & features
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Timeline Settings", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Duration: ${duration}s", fontSize = 12.sp, color = TextLight)
                    Text("5s - 60s", fontSize = 11.sp, color = TextGray)
                }
                Slider(
                    value = duration.toFloat(),
                    onValueChange = { duration = it.toInt() },
                    valueRange = 5f..60f,
                    colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Background Audio Theme", fontSize = 12.sp, color = TextGray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Ambient Cyberpunk", "Cinematic Orchestral", "Deep Bass Loop", "None (Silent)").forEach { theme ->
                        val selected = musicOption == theme
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) RadiantPink else Color(0x15FFFFFF))
                                .border(width = 1.dp, color = BorderGlass, shape = RoundedCornerShape(8.dp))
                                .clickable { musicOption = theme }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = theme, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Generate Auto Subtitles", fontSize = 13.sp, color = Color.White)
                    Switch(
                        checked = subtitlesEnabled,
                        onCheckedChange = { subtitlesEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyan, checkedTrackColor = Color(0x3300F6FF))
                    )
                }
            }
        }

        // Action render button
        item {
            Button(
                onClick = {
                    if (videoPrompt.trim().isNotEmpty()) {
                        viewModel.generateVideo(videoPrompt, duration, cameraControl, musicOption, subtitlesEnabled)
                    } else {
                        Toast.makeText(context, "Please enter scene details first", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(12.dp),
                enabled = !isVideoGenerating
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(NeonPurple, RadiantPink)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isVideoGenerating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MovieCreation, "Generate Video", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Direct Cinematic Scene", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. TALKING AVATAR SCREEN
// ==========================================
@Composable
fun TalkingAvatarScreen(viewModel: AIStudioViewModel) {
    var avatarStyle by remember { mutableStateOf("Realistic Business") }
    var scriptText by remember { mutableStateOf("") }
    var voiceSelection by remember { mutableStateOf("Scarlett (Warm)") }

    val isAvatarGenerating by viewModel.isAvatarGenerating.collectAsState()
    val clonedVoices by viewModel.clonedVoices.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("AI Avatar Presenter Studio", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Animate high fidelity talking avatars synced dynamically with voiceovers.", fontSize = 12.sp, color = TextGray)
        }

        // Script input card
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Speech narration script", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = scriptText,
                    onValueChange = { scriptText = it },
                    placeholder = { Text("Write speech script for the talking avatar. Face lips and eyes will fully sync...", color = TextGray, fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0EFFFFFF),
                        unfocusedContainerColor = Color(0x05FFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }
        }

        // Avatar style choose card
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Select Presenter Profile", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))

                val avatars = listOf(
                    Triple("Realistic Business", "Professional video presenting", "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150"),
                    Triple("Casual Creator", "Modern social media vlogging", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150"),
                    Triple("Anime Vtuber", "Artistic virtual streamer", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=150"),
                    Triple("Futuristic Cyborg", "Sci-fi narration", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150")
                )

                avatars.forEach { (title, subtitle, imgUrl) ->
                    val selected = avatarStyle == title
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) Color(0x2200F6FF) else Color(0x08FFFFFF))
                            .border(width = 1.dp, color = if (selected) ElectricCyan else BorderGlass, shape = RoundedCornerShape(8.dp))
                            .clickable { avatarStyle = title }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = imgUrl,
                            contentDescription = title,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Gray),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(subtitle, color = TextGray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Voice profile card
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Avatar Voice Profile", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))

                val speakersList = listOf("Scarlett (Warm)", "Liam (Deep)", "Marcus (Narrator)") + clonedVoices.map { it.name }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    speakersList.forEach { voice ->
                        val selected = voiceSelection == voice
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) RadiantPink else Color(0x15FFFFFF))
                                .border(width = 1.dp, color = BorderGlass, shape = RoundedCornerShape(8.dp))
                                .clickable { voiceSelection = voice }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = voice, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Action render button
        item {
            Button(
                onClick = {
                    if (scriptText.trim().isNotEmpty()) {
                        viewModel.generateAvatarVideo(avatarStyle, scriptText, voiceSelection)
                    } else {
                        Toast.makeText(context, "Please write script text first", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(12.dp),
                enabled = !isAvatarGenerating
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(NeonPurple, RadiantPink)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isAvatarGenerating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Face, "Render Avatar", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Synthesize Lip-Synced Video", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. PROMPT LIBRARY SCREEN
// ==========================================
@Composable
fun PromptLibraryScreen(viewModel: AIStudioViewModel) {
    val prompts by viewModel.prompts.collectAsState()
    
    var selectedTab by remember { mutableStateOf("All") }
    var newTitle by remember { mutableStateOf("") }
    var newContent by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Image") }
    var showAddDialog by remember { mutableStateOf(false) }
    
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Title block
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Prompt Engine Library", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Access and save highly crafted prompt styles offline.", fontSize = 12.sp, color = TextGray)
            }
            IconButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(NeonPurple, ElectricCyan)))
                    .size(36.dp)
            ) {
                Icon(Icons.Default.Add, "Add Prompt", tint = Color.White)
            }
        }

        // Search Category selection Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Image", "Video", "Speech", "Avatar").forEach { tab ->
                val selected = selectedTab == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) ElectricCyan else Color(0x10FFFFFF))
                        .border(width = 1.dp, color = BorderGlass, shape = RoundedCornerShape(8.dp))
                        .clickable { selectedTab = tab }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tab,
                        color = if (selected) Color.Black else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Prompts scroll list
        val filteredPrompts = if (selectedTab == "All") prompts else prompts.filter { it.category == selectedTab }
        
        if (filteredPrompts.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .glassCard()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No matching saved prompts found. Add your first custom template!", color = TextGray, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredPrompts) { p ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when (p.category) {
                                            "Image" -> ElectricCyan.copy(alpha = 0.2f)
                                            "Video" -> NeonPurple.copy(alpha = 0.2f)
                                            "Speech" -> RadiantPink.copy(alpha = 0.2f)
                                            else -> Color.Yellow.copy(alpha = 0.2f)
                                        }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = p.category.uppercase(),
                                    fontSize = 9.sp,
                                    color = when (p.category) {
                                        "Image" -> ElectricCyan
                                        "Video" -> NeonPurple
                                        "Speech" -> RadiantPink
                                        else -> Color.Yellow
                                    },
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = p.title,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.togglePromptFavorite(p) }) {
                                Icon(
                                    imageVector = if (p.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Fav",
                                    tint = if (p.isFavorite) RadiantPink else TextGray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { viewModel.deletePrompt(p.id) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        SelectionContainer {
                            Text(text = p.content, color = TextLight, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    // Copy prompt context and navigate
                                    Toast.makeText(context, "Prompt content applied to active studio", Toast.LENGTH_SHORT).show()
                                    val destination = when (p.category) {
                                        "Image" -> "image_gen"
                                        "Video" -> "video_gen"
                                        "Speech" -> "voice_studio"
                                        else -> "avatar"
                                    }
                                    viewModel.navigateTo(destination)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x1A00F6FF)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, "Use", tint = ElectricCyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Load in Studio", fontSize = 10.sp, color = ElectricCyan)
                            }
                        }
                    }
                }
            }
        }

        // Add prompt dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                containerColor = DeepViolet,
                title = { Text("Save Custom Prompt", color = Color.White) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            placeholder = { Text("Enter prompt short label") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextField(
                            value = newContent,
                            onValueChange = { newContent = it },
                            placeholder = { Text("Write highly detailed prompt contents here...") },
                            modifier = Modifier.fillMaxWidth().height(100.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Image", "Video", "Speech", "Avatar").forEach { cat ->
                                val selected = newCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) NeonPurple else Color(0x10FFFFFF))
                                        .clickable { newCategory = cat }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(cat, color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newTitle.trim().isNotEmpty() && newContent.trim().isNotEmpty()) {
                                viewModel.savePromptToLibrary(newTitle, newContent, newCategory)
                                newTitle = ""
                                newContent = ""
                                showAddDialog = false
                            } else {
                                Toast.makeText(context, "Fill prompt values first", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel", color = TextGray)
                    }
                }
            )
        }
    }
}

// ==========================================
// 8. SUBSCRIPTION SYSTEM SCREEN (STRIPE / PAYPAL / RAZORPAY SIMULATION)
// ==========================================
@Composable
fun SubscriptionScreen(viewModel: AIStudioViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val context = LocalContext.current
    var isCheckingOut by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text("Pro SaaS Subscriptions", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Unlock unlimited credits, 4K rendering models, and premium cloned voices.", fontSize = 12.sp, color = TextGray, textAlign = TextAlign.Center)
        }

        // Free plan card
        item {
            PricingTierCard(
                planName = "Free Core",
                price = "$0 / month",
                credits = "1,000 credits limit",
                features = listOf("Basic Text-to-Speech synthesis", "Standard Text-to-Image models", "720p Video generation", "Local workspace storage"),
                actionLabel = "Current Plan",
                isActive = userProfile.plan == "Free",
                onSelect = { }
            )
        }

        // Pro Plan card
        item {
            PricingTierCard(
                planName = "Studio Pro",
                price = "$29 / month",
                credits = "5,000 monthly credits",
                features = listOf("HD speech voices + 2 cloned voice slots", "4K Image upscaling rendering", "1080p high quality video timelines", "Priority cloud processing", "Stripe, Razorpay, & PayPal enabled"),
                actionLabel = "Upgrade to Pro",
                isActive = userProfile.plan == "Pro",
                highlight = true,
                onSelect = { isCheckingOut = "Pro" }
            )
        }

        // Premium plan card
        item {
            PricingTierCard(
                planName = "Enterprise Premium",
                price = "$99 / month",
                credits = "15,000 monthly credits",
                features = listOf("Unlimited talking avatars generation", "Unlimited cloned voice profiles", "Full cinematic 4K camera motion directing", "Custom prompt analytics tools", "Enterprise secure encryption"),
                actionLabel = "Upgrade to Premium",
                isActive = userProfile.plan == "Premium",
                onSelect = { isCheckingOut = "Premium" }
            )
        }

        // Checkout process modal simulation
        if (isCheckingOut != null) {
            item {
                AlertDialog(
                    onDismissRequest = { isCheckingOut = null },
                    containerColor = DeepViolet,
                    title = { Text("Secured Gateway Checkout", color = Color.White) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("You are buying the AI Studio $isCheckingOut Plan.", color = TextLight, fontSize = 13.sp)
                            Text("Select Payment Gateway:", color = TextGray, fontSize = 12.sp)
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            Toast.makeText(context, "Processing Stripe payment...", Toast.LENGTH_SHORT).show()
                                            delay(2000)
                                            viewModel.upgradePlan(isCheckingOut!!)
                                            Toast.makeText(context, "Payment successful! Pro credentials applied.", Toast.LENGTH_LONG).show()
                                            isCheckingOut = null
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6772E5)), // Stripe purple
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Stripe")
                                }
                                Button(
                                    onClick = {
                                        scope.launch {
                                            Toast.makeText(context, "Processing PayPal validation...", Toast.LENGTH_SHORT).show()
                                            delay(2000)
                                            viewModel.upgradePlan(isCheckingOut!!)
                                            Toast.makeText(context, "PayPal Authorized! Balance refreshed.", Toast.LENGTH_LONG).show()
                                            isCheckingOut = null
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF003087)), // Paypal blue
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("PayPal")
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { isCheckingOut = null }) {
                            Text("Cancel Checkout", color = RadiantPink)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PricingTierCard(
    planName: String,
    price: String,
    credits: String,
    features: List<String>,
    actionLabel: String,
    isActive: Boolean,
    highlight: Boolean = false,
    onSelect: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard()
            .background(if (highlight) Color(0x10FF007A) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (highlight) RadiantPink else BorderGlass,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(planName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            if (isActive) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(ElectricCyan.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("ACTIVE", color = ElectricCyan, fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(price, color = ElectricCyan, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text(credits, color = TextGray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        
        Divider(color = BorderGlass, modifier = Modifier.padding(vertical = 12.dp))
        
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            features.forEach { feat ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, "Checked", tint = ElectricCyan, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(feat, color = TextLight, fontSize = 12.sp)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = onSelect,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isActive) Color(0x33FFFFFF) else if (highlight) RadiantPink else NeonPurple
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            enabled = !isActive
        ) {
            Text(actionLabel, color = Color.White)
        }
    }
}

// ==========================================
// 9. ADMIN PANEL SCREEN
// ==========================================
@Composable
fun AdminPanelScreen(viewModel: AIStudioViewModel) {
    var totalUsers by remember { mutableIntStateOf(1402) }
    var revenueAllTime by remember { mutableDoubleStateOf(34091.20) }
    var apiHealthStatus by remember { mutableStateOf(true) }
    var moderationTriggerCount by remember { mutableIntStateOf(14) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Admin Command Analytics", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Platform revenue statistics, moderator configurations, and API system monitors.", fontSize = 12.sp, color = TextGray)
        }

        // Stats Overview cards
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.weight(1f).glassCard().padding(14.dp)) {
                    Column {
                        Icon(Icons.Default.People, "Users", tint = ElectricCyan)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("TOTAL REGISTERED", fontSize = 9.sp, color = TextGray)
                        Text("$totalUsers", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Box(modifier = Modifier.weight(1f).glassCard().padding(14.dp)) {
                    Column {
                        Icon(Icons.Default.AttachMoney, "Revenues", tint = RadiantPink)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("ARR REVENUES", fontSize = 9.sp, color = TextGray)
                        Text("$${"%,.2f".format(revenueAllTime)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // API Status monitors
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("API Services Monitor", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (apiHealthStatus) Color(0x2200FF66) else Color(0x22FF0000))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (apiHealthStatus) "ALL ONLINE" else "ISSUES DETECTED",
                            color = if (apiHealthStatus) Color(0xFF00FF66) else Color.Red,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                val services = listOf(
                    "Google Gemini API" to "Online",
                    "ElevenLabs Speech Synthesis" to "Online",
                    "Stability AI Render Engine" to "Online",
                    "Kling AI Cinematic Video" to "Online",
                    "Fal.ai Compute Network" to "Online"
                )
                services.forEach { (name, status) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(name, color = TextLight, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF00FF66)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(status, color = Color(0xFF00FF66), fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Moderation dashboard simulator
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Safety Prompt Moderation", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Filter flagged queries and configure toxic threshold models.", fontSize = 11.sp, color = TextGray)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Safety block toxic queries", fontSize = 12.sp, color = TextLight)
                        Text("Auto moderate offensive image prompts", fontSize = 10.sp, color = TextGray)
                    }
                    var moderatedToggle by remember { mutableStateOf(true) }
                    Switch(
                        checked = moderatedToggle,
                        onCheckedChange = { moderatedToggle = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyan)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total flagged blocks this month", fontSize = 12.sp, color = TextLight)
                    Text("$moderationTriggerCount incidents", color = RadiantPink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Analytics Graph Simulator
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Render Compute Activity Log (Simulated)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(Color(0xFF07060A))
                        .drawBehind {
                            val w = size.width
                            val h = size.height
                            val path = Path()
                            path.moveTo(0f, h * 0.8f)
                            path.cubicTo(w * 0.2f, h * 0.6f, w * 0.4f, h * 0.2f, w * 0.6f, h * 0.5f)
                            path.cubicTo(w * 0.8f, h * 0.7f, w * 0.9f, h * 0.1f, w, h * 0.4f)
                            drawPath(path, color = ElectricCyan, style = Stroke(width = 4f))
                            
                            val gridLines = 5
                            for (i in 1..gridLines) {
                                val x = w / gridLines * i
                                drawLine(Color(0x1AFFFFFF), Offset(x, 0f), Offset(x, h))
                            }
                        }
                )
            }
        }
    }
}

// ==========================================
// 10. PROFILE & VOICE CLONING SCREEN
// ==========================================
@Composable
fun ProfileScreen(viewModel: AIStudioViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val clonedVoices by viewModel.clonedVoices.collectAsState()
    val isCloningVoice by viewModel.isCloningVoice.collectAsState()
    
    var customVoiceName by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Female") }
    var selectedAccent by remember { mutableStateOf("US English") }

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("User Workspace & Identity", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Manage subscription levels, credential secrets, and cloned speakers.", fontSize = 12.sp, color = TextGray)
        }

        // Profile Identity Details
        item {
            Row(
                modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(NeonPurple, ElectricCyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userProfile.name.take(1),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(userProfile.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(userProfile.email, color = TextGray, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(RadiantPink.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(userProfile.plan, color = RadiantPink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Custom Cloned Voices manager
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Voice Cloning Synthesis Studio", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Upload an audio sample file or speak to synthesize high fidelity voice clones.", fontSize = 11.sp, color = TextGray)
                Spacer(modifier = Modifier.height(14.dp))

                TextField(
                    value = customVoiceName,
                    onValueChange = { customVoiceName = it },
                    placeholder = { Text("Enter clone speaker label (e.g. My Custom Voice)", color = TextGray, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0EFFFFFF),
                        unfocusedContainerColor = Color(0x05FFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Female", "Male", "Neutral").forEach { gen ->
                        val selected = selectedGender == gen
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) ElectricCyan else Color(0x10FFFFFF))
                                .clickable { selectedGender = gen }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(gen, color = if (selected) Color.Black else Color.White, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (customVoiceName.trim().isNotEmpty()) {
                            viewModel.cloneVoice(customVoiceName, selectedGender, selectedAccent)
                            customVoiceName = ""
                        } else {
                            Toast.makeText(context, "Provide speaker voice name first", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RadiantPink),
                    enabled = !isCloningVoice
                ) {
                    if (isCloningVoice) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Icon(Icons.Default.Mic, "Mic", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Record & Synthesize Custom Voice", color = Color.White)
                    }
                }
                
                Spacer(modifier = Modifier.height(14.dp))
                
                Text("Your Cloned AI Speakers", fontSize = 12.sp, color = TextLight, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                if (clonedVoices.isEmpty()) {
                    Text("No custom cloned voices active. Record a mic clip to register.", color = TextGray, fontSize = 11.sp)
                } else {
                    clonedVoices.forEach { voice ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0x05FFFFFF))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(voice.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("${voice.gender} / ${voice.accent}", color = TextGray, fontSize = 10.sp)
                            }
                            IconButton(onClick = { viewModel.deleteVoice(voice.id) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Delete, "Delete", tint = Color.Gray, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        // API Credentials manager
        item {
            Column(modifier = Modifier.fillMaxWidth().glassCard().padding(16.dp)) {
                Text("Integrations & Third-Party API Keys", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Securely register custom paid credentials for ElevenLabs, OpenAI, stability.ai, etc.", fontSize = 11.sp, color = TextGray)
                Spacer(modifier = Modifier.height(12.dp))

                var customElevenLabsKey by remember { mutableStateOf("") }
                TextField(
                    value = customElevenLabsKey,
                    onValueChange = { customElevenLabsKey = it },
                    placeholder = { Text("ElevenLabs API Key (Stored securely offline)", color = TextGray, fontSize = 11.sp) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0EFFFFFF),
                        unfocusedContainerColor = Color(0x05FFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        Toast.makeText(context, "API Key registered securely in local memory", Toast.LENGTH_SHORT).show()
                        customElevenLabsKey = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x2200F6FF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Register Key", color = ElectricCyan)
                }
            }
        }
    }
}

// ==========================================
// 10. AUTHENTICATION SCREEN
// ==========================================
@Composable
fun AuthScreen(viewModel: AIStudioViewModel) {
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassCard()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(NeonPurple, RadiantPink))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.WorkspacePremium, "Logo", tint = Color.White, modifier = Modifier.size(32.dp))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("AI Studio Pro", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Premium Multi-Modal Creative Engine", fontSize = 11.sp, color = ElectricCyan)
            }

            if (!isOtpSent) {
                TextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    placeholder = { Text("Enter your creator email", color = TextGray) },
                    modifier = Modifier.fillMaxWidth().testTag("email_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                TextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    placeholder = { Text("Enter account password", color = TextGray) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Button(
                    onClick = {
                        if (emailInput.trim().isNotEmpty() && passwordInput.trim().isNotEmpty()) {
                            isOtpSent = true
                            Toast.makeText(context, "OTP Verification code sent to $emailInput", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please enter valid email & password credentials", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auth_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                ) {
                    Text("Request OTP Validation", color = Color.White)
                }
            } else {
                Text("We've transmitted a 6-digit verification code to $emailInput for maximum authorization security.", color = TextGray, fontSize = 12.sp, textAlign = TextAlign.Center)
                
                TextField(
                    value = otpInput,
                    onValueChange = { otpInput = it },
                    placeholder = { Text("Enter 6-Digit Code", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Button(
                    onClick = {
                        if (otpInput.length >= 4) {
                            viewModel.loginUser(emailInput, "Email")
                            Toast.makeText(context, "Identity Authorized! Workspace open.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Invalid 6-digit validation OTP", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                ) {
                    Text("Verify Identity & Enter", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                TextButton(onClick = { isOtpSent = false }) {
                    Text("Back to Login", color = RadiantPink)
                }
            }

            Divider(color = BorderGlass)

            // Social Logins simulation
            Text("Alternative authorized access", color = TextGray, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        viewModel.loginUser("google.creator@gmail.com", "Google")
                        Toast.makeText(context, "Authorized via Google Identity Services", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x1BFFFFFF))
                ) {
                    Text("Google", color = Color.White, fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        viewModel.loginUser("apple.creator@icloud.com", "Apple")
                        Toast.makeText(context, "Authorized via Apple Secure Enclave", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x1BFFFFFF))
                ) {
                    Text("Apple", color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

// ==========================================
// AUDIO WAVEFORM SIMULATOR
// ==========================================
@Composable
fun AudioWaveformSim() {
    val transition = rememberInfiniteTransition(label = "wave")
    val heights = List(15) { index ->
        transition.animateFloat(
            initialValue = 10f,
            targetValue = 60f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 300 + (index * 40), easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$index"
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF07060A)),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        heights.forEach { h ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .width(4.dp)
                    .height(h.value.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.linearGradient(listOf(ElectricCyan, RadiantPink)))
            )
        }
    }
}

// ==========================================
// VIDEO TIMELINE SIMULATOR
// ==========================================
@Composable
fun VideoPlayerSim() {
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0.4f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                delay(50)
                progress = (progress + 0.005f)
                if (progress >= 1.0f) progress = 0.0f
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF07060A))
            .border(1.dp, BorderGlass)
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(Color.Black)
                .drawBehind {
                    // Draw futuristic space scene simulation
                    drawRect(Color(0xFF020108))
                    drawCircle(Color(0x339E00FF), radius = progress * size.width, center = Offset(size.width / 2, size.height / 2))
                    drawCircle(Color(0x5500F6FF), radius = 10f, center = Offset(size.width * progress, size.height * 0.4f))
                }
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { isPlaying = !isPlaying }, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = ElectricCyan
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = ElectricCyan,
                trackColor = Color(0x33FFFFFF),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "00:${"%02d".format((progress * 15).toInt())} / 00:15",
                fontSize = 10.sp,
                color = TextLight,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

// ==========================================
// AVATAR TALKING ANIMATOR SIMULATOR
// ==========================================
@Composable
fun TalkingAvatarSim() {
    val transition = rememberInfiniteTransition(label = "avatar")
    
    // Animate custom mouth offset to simulate speaking
    val mouthYOffset by transition.animateFloat(
        initialValue = 2f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(240, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mouth"
    )

    // Animate eye blinking
    val eyeScaleY by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eye"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF07060A))
            .border(1.dp, BorderGlass),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(100.dp)) {
            val center = Offset(size.width / 2, size.height / 2)
            
            // Draw head outline
            drawCircle(
                brush = Brush.radialGradient(listOf(DeepViolet, Color(0xFF0F0E17))),
                radius = 45.dp.toPx(),
                center = center
            )
            
            // Draw eyes
            val leftEye = Offset(center.x - 15.dp.toPx(), center.y - 10.dp.toPx())
            val rightEye = Offset(center.x + 15.dp.toPx(), center.y - 10.dp.toPx())
            drawCircle(Color(0xFF00F6FF), radius = 4.dp.toPx() * eyeScaleY, center = leftEye)
            drawCircle(Color(0xFF00F6FF), radius = 4.dp.toPx() * eyeScaleY, center = rightEye)

            // Draw glowing customized mouth speaking
            val mouthPath = Path()
            mouthPath.moveTo(center.x - 12.dp.toPx(), center.y + 12.dp.toPx())
            mouthPath.quadraticTo(
                center.x, center.y + 12.dp.toPx() + mouthYOffset,
                center.x + 12.dp.toPx(), center.y + 12.dp.toPx()
            )
            drawPath(mouthPath, color = Color(0xFFFF007A), style = Stroke(width = 3.dp.toPx()))
        }
    }
}
