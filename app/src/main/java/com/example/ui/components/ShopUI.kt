package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.models.CartItem
import com.example.data.models.PlacedOrder
import com.example.data.models.Product
import com.example.data.models.ProductsData
import com.example.data.models.WeightOption
import com.example.viewmodel.ShopViewModel

@Composable
fun MainShopLayout(
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentScreen by viewModel.currentScreen.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val isCartDrawerOpen by viewModel.isCartDrawerOpen.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                BottomNavigationBar(
                    currentScreen = currentScreen,
                    cartCount = cartItems.sumOf { it.quantity },
                    onNavigate = { screen ->
                        if (screen == "cart") {
                            viewModel.openCartDrawer()
                        } else {
                            viewModel.navigateTo(screen)
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingSupportButtons(
                    onWhatsAppClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://wa.me/8801700669988?text=হ্যালো চাল পাঠাও! আমি আপনাদের পণ্য সম্পর্কে জানতে চাই।")
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "হোয়াটসঅ্যাপ ইনস্টল করা নেই", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onCallClick = {
                        try {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:01700669988")
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "ফোন ডায়াল করা যাচ্ছে না", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                    },
                    label = "ScreenTransition"
                ) { targetScreen ->
                    when (targetScreen) {
                        "home" -> HomeScreen(viewModel)
                        "categories" -> CategoriesScreen(viewModel)
                        "cart" -> CartScreen(viewModel)
                        "track_order" -> TrackOrderScreen(viewModel)
                        "info" -> InfoScreen()
                        "checkout" -> CheckoutScreen(viewModel)
                        "order_success" -> OrderSuccessScreen(viewModel)
                    }
                }

                // Global detailed view modal
                val selectedProduct by viewModel.selectedProduct.collectAsState()
                val selectedWeightOption by viewModel.selectedWeightOption.collectAsState()

                selectedProduct?.let { product ->
                    ProductDetailDialog(
                        product = product,
                        selectedOption = selectedWeightOption,
                        onOptionSelect = { viewModel.selectWeightOption(it) },
                        onDismiss = { viewModel.selectProduct(null) },
                        onAddToCart = { option, quantity ->
                            viewModel.addProductToCart(product, option, quantity)
                        }
                    )
                }

                // Floating Cart Button (Floating beautifully on compatible main screens)
                if (!isCartDrawerOpen && currentScreen in listOf("home", "categories", "track_order", "info")) {
                    FloatingCartButton(
                        itemCount = cartItems.sumOf { it.quantity },
                        onClick = { viewModel.openCartDrawer() },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 76.dp, end = 16.dp)
                    )
                }
            }
        }

        // Global Slide-out Cart Drawer Overlay (Slides beautifully from right, covers bottom nav)
        CartDrawerOverlay(viewModel = viewModel)
    }
}

// 1. Bottom Navigation Bar
@Composable
fun BottomNavigationBar(
    currentScreen: String,
    cartCount: Int,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        val items = listOf(
            NavigationItem("home", "হোম", Icons.Default.Home, Icons.Outlined.Home, "home_tab_button"),
            NavigationItem("categories", "ক্যাটাগরি", Icons.Default.Menu, Icons.Outlined.Menu, "categories_tab_button"),
            NavigationItem("cart", "কার্ট", Icons.Default.ShoppingCart, Icons.Outlined.ShoppingCart, "cart_tab_button", badgeCount = cartCount),
            NavigationItem("track_order", "ট্র্যাক অর্ডার", Icons.Default.LocalShipping, Icons.Outlined.LocalShipping, "track_tab_button"),
            NavigationItem("info", "সহায়তা", Icons.Default.Info, Icons.Outlined.Info, "info_tab_button")
        )

        items.forEach { item ->
            val isSelected = currentScreen == item.id || (item.id == "cart" && currentScreen == "checkout") || (item.id == "cart" && currentScreen == "order_success")
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.id) },
                icon = {
                    Box {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (item.badgeCount > 0) {
                            Badge(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 8.dp, y = (-4).dp),
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White
                            ) {
                                Text(
                                    text = item.badgeCount.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.testTag(item.testTag)
            )
        }
    }
}

data class NavigationItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val badgeCount: Int = 0
)

// 2. Floating Contact Buttons (WhatsApp + Phone)
@Composable
fun FloatingSupportButtons(
    onWhatsAppClick: () -> Unit,
    onCallClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FloatingActionButton(
            onClick = onWhatsAppClick,
            containerColor = Color(0xFF25D366),
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .size(54.dp)
                .testTag("whatsapp_button")
        ) {
            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = "WhatsApp Support",
                modifier = Modifier.size(26.dp)
            )
        }

        FloatingActionButton(
            onClick = onCallClick,
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            shape = CircleShape,
            modifier = Modifier
                .size(54.dp)
                .testTag("call_button")
        ) {
            Icon(
                imageVector = Icons.Default.Phone,
                contentDescription = "Call Us Support",
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// 3. Home Screen Component
@Composable
fun HomeScreen(viewModel: ShopViewModel) {
    val countdownTimer by viewModel.flashSaleTimeLeft.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val flashSaleProducts = remember { ProductsData.products.filter { it.isFlashSale } }
    val comboProducts = remember { ProductsData.products.filter { it.isCombo } }
    val healthyProducts = remember { ProductsData.products.filter { it.category in listOf("খাঁটি ঘি", "প্রাকৃতিক মধু", "বাদাম ও বীজ") && !it.isFlashSale && !it.isCombo } }
    val riceProducts = remember { ProductsData.products.filter { it.category == "চাল" && !it.isFlashSale } }

    val filteredProducts = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else {
            ProductsData.products.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero / Banner Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "চাল পাঠাও অর্গানিক ব্যানার",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = "Logo icon",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(20.dp)
                            )
                        }
                        Text(
                            text = "চাল পাঠাও",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "১০০% খাঁটি ও সেরা অর্গানিক পণ্য সরাসরি আপনাদের দুয়ারে!",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Live Search Section
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("খুজছেন? বাসমতি চাল, গাওয়া ঘি, মধু...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    singleLine = true
                )
            }
        }

        if (searchQuery.isNotBlank()) {
            item {
                Text(
                    text = "অনুসন্ধানের ফলাফল (${filteredProducts.size}টি পণ্য)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            if (filteredProducts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "No results",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "দুঃখিত, কোনো ম্যাচিং পণ্য পাওয়া যায়নি!",
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        filteredProducts.forEach { product ->
                            VerticalProductItemRow(product = product, onSelect = { viewModel.selectProduct(product) })
                        }
                    }
                }
            }
        } else {
            // Normal Homepage Sections
            item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Flash Sale",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ফ্ল্যাশ সেল অফার!",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.error,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = countdownTimer,
                                fontSize = 14.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(flashSaleProducts) { product ->
                        ProductHorizontalCard(
                            product = product,
                            onProductClick = { viewModel.selectProduct(product) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = "Combo Deals",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "সাশ্রয়ী কম্বো ডিল",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(comboProducts) { product ->
                        ComboProductHorizontalCard(
                            product = product,
                            onProductClick = { viewModel.selectProduct(product) }
                        )
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Grade,
                                contentDescription = "Top Selling",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "টপ সেলিং অর্গানিক ফুড",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    healthyProducts.forEach { product ->
                        VerticalProductItemRow(
                            product = product,
                            onSelect = { viewModel.selectProduct(product) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.RiceBowl,
                        contentDescription = "Premium Rice",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "আমাদের সেরা চাল সমূহ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    riceProducts.forEach { product ->
                        VerticalProductItemRow(
                            product = product,
                            onSelect = { viewModel.selectProduct(product) }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                CustomerTestimonialsSection()
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "শতভাগ খাঁটি",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "আমাদের প্রতিশ্রুতিঃ শতভাগ খাঁটি ও নিরাপদ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "আমরা নিজস্ব তত্ত্বাবধানে উৎপাদিত খাঁটি চাল ও মধু সরাসরি গ্রাহকদের পৌঁছে দেই। কোনো প্রিজারভেটিভ বা কেমিক্যাল মুক্ত সেরা অর্গানিক পণ্য পাওয়ার বিশ্বস্ত ঠিকানা 'চাল পাঠাও'।",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// 4. Horizontal Product Card for Flash Sale
@Composable
fun ProductHorizontalCard(
    product: Product,
    onProductClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onProductClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (product.category == "চাল") Icons.Default.RiceBowl else Icons.Default.BakeryDining,
                        contentDescription = "Product Category",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        modifier = Modifier.size(64.dp)
                    )
                }

                product.tags.firstOrNull()?.let { tag ->
                    Surface(
                        color = MaterialTheme.colorScheme.error,
                        shape = RoundedCornerShape(topStart = 0.dp, bottomEnd = 8.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = tag,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "ছাড়!",
                        color = MaterialTheme.colorScheme.onSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = product.defaultWeight,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "৳${product.defaultPrice.toInt()}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    product.originalPrice?.let { orig ->
                        Text(
                            text = "৳${orig.toInt()}",
                            fontSize = 11.sp,
                            textDecoration = TextDecoration.LineThrough,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

// 5. Horizontal Card for Combos
@Composable
fun ComboProductHorizontalCard(
    product: Product,
    onProductClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onProductClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            )
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingBag,
                    contentDescription = "Combo",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.Center)
                )

                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(bottomEnd = 12.dp)
                ) {
                    Text(
                        text = "সাশ্রয়ী প্যাকেজ",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                product.tags.firstOrNull()?.let { tag ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = tag,
                            color = MaterialTheme.colorScheme.onSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "কম্বো অফার",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "৳${product.defaultPrice.toInt()}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    product.originalPrice?.let { orig ->
                        Text(
                            text = "৳${orig.toInt()}",
                            fontSize = 12.sp,
                            textDecoration = TextDecoration.LineThrough,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

// 6. Vertical List Item row for Organic / Rice Products
@Composable
fun VerticalProductItemRow(
    product: Product,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val icon = when (product.category) {
                    "চাল" -> Icons.Default.RiceBowl
                    "খাঁটি ঘি" -> Icons.Default.BakeryDining
                    "প্রাকৃতিক মধু" -> Icons.Default.Hive
                    "খাঁটি মসলা" -> Icons.Default.Spa
                    "বাদাম ও বীজ" -> Icons.Default.Eco
                    "ডাল ও আটা" -> Icons.Default.Agriculture
                    else -> Icons.Default.ShoppingBag
                }
                Icon(
                    imageVector = icon,
                    contentDescription = product.category,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )

                product.tags.firstOrNull()?.let { tag ->
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(bottomEnd = 4.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = tag,
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = product.category,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "৳${product.defaultPrice.toInt()}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "(${product.defaultWeight})",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onSelect,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier
                    .wrapContentSize()
                    .testTag("buy_button_${product.id}")
            ) {
                Text(text = "কিনুন", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 7. Customer Testimonials (গ্রাহক রিভিউ)
@Composable
fun CustomerTestimonialsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.RateReview,
                contentDescription = "গ্রাহক মতামত",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "আমাদের গ্রাহকদের সন্তুষ্টি",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val reviews = listOf(
            Testimonial("সাফিয়া বেগম", "ধানমন্ডি, গৃহিণী", " চাল পাঠাও-এর বাসমতি চাল সত্যই অসাধারণ! গন্ধ ও আকার দুটোই দারুণ। এদের ডেলিভারি সার্ভিসও খুব দ্রুত। আমি খুশি!", 5),
            Testimonial("আরিফুল হাসান", "উত্তরা, চাকুরিজীবী", "খাঁটি গাওয়া ঘি খুঁজে হয়রান হচ্ছিলাম, পরে এদের ঘি নিয়ে পুরোপুরি মুগ্ধ! শতভাগ রাজকীয় সুঘ্রাণ। এখন প্রায়ই অর্ডার করি।", 5),
            Testimonial("ড. তানভীর জামান", "আজিমপুর, শিক্ষক", "সুন্দরবনের মধু একদম প্রাকৃতিক। কোনো প্রিজারভেটিভ গন্ধ নেই। খাঁটি পণ্য দেওয়ার জন্য চাল পাঠাও টিমকে ধন্যবাদ!", 5)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(reviews) { r ->
                Card(
                    modifier = Modifier
                        .width(260.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = r.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = r.location,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                repeat(r.stars) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Star",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = r.text,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

data class Testimonial(
    val name: String,
    val location: String,
    val text: String,
    val stars: Int
)

// 8. Categories Tab Screen
@Composable
fun CategoriesScreen(viewModel: ShopViewModel) {
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val categories = remember { ProductsData.categories }
    val products = remember { ProductsData.products }

    val filteredProducts = remember(selectedCategory) {
        products.filter { it.category == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = "মেইন মেনু",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "আমাদের পণ্যসমুহ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .width(110.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectCategory(cat) }
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.surface
                                else Color.Transparent
                            )
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(16.dp)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 8.dp)
            ) {
                if (filteredProducts.isEmpty()) {
                    Text(
                        text = "এই ক্যাটাগরিতে কোনো পণ্য পাওয়া যায়নি।",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.Center)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(1),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredProducts) { product ->
                            VerticalProductItemRow(
                                product = product,
                                onSelect = { viewModel.selectProduct(product) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// DETAILED PRODUCT GALLERY CAROUSEL & LIGHTBOX
// ==========================================

data class CarouselSlide(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val badgeText: String,
    val highlightColor: Color,
    val description: String
)

@Composable
fun ProductDetailCarousel(product: Product) {
    var activeSlideIndex by remember { mutableStateOf(0) }
    var showLightbox by remember { mutableStateOf(false) }

    val slides = remember(product) {
        val catIcon = when (product.category) {
            "চাল" -> Icons.Default.RiceBowl
            "খাঁটি ঘি" -> Icons.Default.BakeryDining
            "প্রাকৃতিক মধু" -> Icons.Default.Hive
            "খাঁটি মসলা" -> Icons.Default.Spa
            "বাদাম ও বীজ" -> Icons.Default.Eco
            "ডাল ও আটা" -> Icons.Default.Agriculture
            else -> Icons.Default.ShoppingBag
        }

        listOf(
            CarouselSlide(
                title = product.name,
                subtitle = "১০০% প্রিমিয়াম ও খাঁটি",
                icon = catIcon,
                badgeText = "অরগানিক",
                highlightColor = Color(0xFFE2F3E9),
                description = "রাসায়নিক মুক্ত ও শতভাগ প্রাকৃতিক উপায়ে প্রস্তুতকৃত প্রিমিয়াম কোয়ালিটি।"
            ),
            CarouselSlide(
                title = "নিশ্চিত খাঁটি মান",
                subtitle = "ল্যাব টেস্টেড ও সার্টিফাইড",
                icon = Icons.Default.CheckCircle,
                badgeText = "মান নিশ্চিত",
                highlightColor = Color(0xFFFFF7E6),
                description = "আমাদের প্রতিটা ব্যাচ কঠোরভাবে গুণমান ও বিশুদ্ধতা পরীক্ষা করা হয়।"
            ),
            CarouselSlide(
                title = "সরাসরি খামার থেকে দুয়ারে",
                subtitle = "মধ্যস্বত্বভোগী ছাড়া সোর্সিং",
                icon = Icons.Default.ShoppingCart,
                badgeText = "সরাসরি সোর্স",
                highlightColor = Color(0xFFE6F4FF),
                description = "উৎপাদক ও কৃষকদের খামার থেকে সরাসরি আপনার রান্নাঘরে পৌঁছে দেওয়া হয়।"
            ),
            CarouselSlide(
                title = "টাকা ফেরত গ্যারান্টি",
                subtitle = "শতভাগ কাস্টমার সন্তুষ্টি",
                icon = Icons.Default.ThumbUp,
                badgeText = "১০০% ট্রাস্ট",
                highlightColor = Color(0xFFFBE6EC),
                description = "মান নিয়ে কোনো সংশয় থাকলে, কোনো প্রশ্ন করা ছাড়াই রিফান্ড দেওয়া হবে।"
            )
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(slides[activeSlideIndex].highlightColor)
                .clickable { showLightbox = true }
                .pointerInput(product) {
                    var totalDrag = 0f
                    detectDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onDragEnd = {
                            if (totalDrag > 80) {
                                activeSlideIndex = if (activeSlideIndex == 0) slides.size - 1 else activeSlideIndex - 1
                            } else if (totalDrag < -80) {
                                activeSlideIndex = if (activeSlideIndex == slides.size - 1) 0 else activeSlideIndex + 1
                            }
                        },
                        onDragCancel = {},
                        onDrag = { change, dragAmount ->
                            change.consume()
                            totalDrag += dragAmount.x
                        }
                    )
                }
        ) {
            AnimatedContent(
                targetState = activeSlideIndex,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { width -> width } + fadeIn()) togetherWith
                                (slideOutHorizontally { width -> -width } + fadeOut())
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn()) togetherWith
                                (slideOutHorizontally { width -> width } + fadeOut())
                    }
                },
                label = "CarouselSlideTransition",
                modifier = Modifier.fillMaxSize()
            ) { slideIdx ->
                val slide = slides[slideIdx]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = slide.badgeText,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .align(Alignment.CenterStart)
                            .padding(top = 16.dp)
                    ) {
                        Text(
                            text = slide.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2C3E50),
                            maxLines = 1
                        )
                        Text(
                            text = slide.subtitle,
                            fontSize = 11.sp,
                            color = Color(0xFF7F8C8D),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = slide.description,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            color = Color(0xFF34495E),
                            maxLines = 3
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .align(Alignment.CenterEnd)
                            .background(Color.White.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = slide.icon,
                            contentDescription = slide.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f)),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(28.dp)
                    .clickable { showLightbox = true }
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = "Zoom In",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        activeSlideIndex = if (activeSlideIndex == 0) slides.size - 1 else activeSlideIndex - 1
                    },
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .background(Color.White.copy(alpha = 0.4f), CircleShape)
                        .size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back Slide",
                        tint = Color.Black.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = {
                        activeSlideIndex = if (activeSlideIndex == slides.size - 1) 0 else activeSlideIndex + 1
                    },
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .background(Color.White.copy(alpha = 0.4f), CircleShape)
                        .size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Next Slide",
                        tint = Color.Black.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            slides.forEachIndexed { idx, _ ->
                val isSelected = activeSlideIndex == idx
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (isSelected) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        )
                        .clickable { activeSlideIndex = idx }
                )
            }
        }
    }

    if (showLightbox) {
        ProductLightboxDialog(
            slides = slides,
            initialIndex = activeSlideIndex,
            onDismiss = { showLightbox = false }
        )
    }
}

@Composable
fun ProductLightboxDialog(
    slides: List<CarouselSlide>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    var activeIdx by remember { mutableStateOf(initialIndex) }
    var scale by remember { mutableStateOf(1.0f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.94f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "লাইটবক্স গ্যালারি",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "পণ্যটি নিবিড়ভাবে পরিদর্শন করুন",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.15f), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Lightbox",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(slides[activeIdx].highlightColor)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1.0f) {
                                        scale = 1.0f
                                        offsetX = 0f
                                        offsetY = 0f
                                    } else {
                                        scale = 2.2f
                                    }
                                }
                            )
                        }
                        .pointerInput(Unit) {
                            var totalX = 0f
                            detectDragGestures(
                                onDragStart = { totalX = 0f },
                                onDragEnd = {
                                    if (scale <= 1.1f) {
                                        if (totalX > 80) {
                                            activeIdx = if (activeIdx == 0) slides.size - 1 else activeIdx - 1
                                        } else if (totalX < -80) {
                                            activeIdx = if (activeIdx == slides.size - 1) 0 else activeIdx + 1
                                        }
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    if (scale > 1.1f) {
                                        offsetX += dragAmount.x
                                        offsetY += dragAmount.y
                                    } else {
                                        totalX += dragAmount.x
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val slide = slides[activeIdx]

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .background(Color.White.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = slide.icon,
                                contentDescription = slide.title,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = slide.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2C3E50),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = slide.subtitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF7F8C8D),
                            textAlign = TextAlign.Center
                        )
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "জুমঃ ${String.format("%.1f", scale)}x",
                            color = Color.White,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = slides[activeIdx].description,
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                scale = (scale - 0.3f).coerceAtLeast(1.0f)
                                if (scale == 1.0f) {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            },
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.12f), CircleShape)
                                .size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Zoom Out",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Text(
                            text = "জুম লেভেল",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        IconButton(
                            onClick = {
                                scale = (scale + 0.3f).coerceIn(1.0f, 3.0f)
                            },
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.12f), CircleShape)
                                .size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Zoom In",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                scale = 1.0f
                                offsetX = 0f
                                offsetY = 0f
                                activeIdx = if (activeIdx == 0) slides.size - 1 else activeIdx - 1
                            },
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.12f), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Prev",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = "${activeIdx + 1}/${slides.size}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = {
                                scale = 1.0f
                                offsetX = 0f
                                offsetY = 0f
                                activeIdx = if (activeIdx == slides.size - 1) 0 else activeIdx + 1
                            },
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.12f), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "টেনে ঘুরিয়ে দেখুন • ডাবল ট্যাপ করে জুম রিসেট করুন",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

// 9. Product Details & Weight Selector Dialog
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailDialog(
    product: Product,
    selectedOption: WeightOption?,
    onOptionSelect: (WeightOption) -> Unit,
    onDismiss: () -> Unit,
    onAddToCart: (WeightOption, Int) -> Unit
) {
    var quantity by remember { mutableStateOf(1) }
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = product.category,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = product.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(10.dp))

                ProductDetailCarousel(product = product)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = product.description,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "ওজন / সাইজ নির্বাচন করুনঃ",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    product.options.forEach { opt ->
                        val isSelected = opt.weight == selectedOption?.weight
                        Surface(
                            modifier = Modifier
                                .clickable { onOptionSelect(opt) }
                                .testTag("weight_chip_${opt.weight}"),
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "${opt.weight} - ৳${opt.price.toInt()}",
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .size(32.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                        }

                        Text(
                            text = quantity.toString(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )

                        IconButton(
                            onClick = { quantity++ },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        val totalPrice = (selectedOption?.price ?: 0.0) * quantity
                        Text(
                            text = "মোটঃ ৳${totalPrice.toInt()}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "বাতিল")
                    }

                    Button(
                        onClick = {
                            selectedOption?.let {
                                onAddToCart(it, quantity)
                                onDismiss()
                                Toast.makeText(context, "কার্টে সফলভাবে যুক্ত হয়েছে!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("add_to_cart_confirm"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(text = "কার্টে যোগ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 10. Cart Screen
@Composable
fun CartScreen(viewModel: ShopViewModel) {
    val items by viewModel.cartItems.collectAsState()
    val subtotal = items.sumOf { it.totalPrice }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "শপিং কার্ট",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "আমার শপিং কার্ট",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (items.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.RemoveShoppingCart,
                    contentDescription = "Empty Cart",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "আপনার কার্টটি একদম ফাঁকা!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "নতুন পণ্য যোগ করতে হোম পেজ বা ক্যাটাগরি মেনু ব্রাউজ করুন।",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(top = 4.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { viewModel.navigateTo("home") },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "নতুন পণ্য খুঁজুন")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (item.category == "চাল") Icons.Default.RiceBowl else Icons.Default.ShoppingBag,
                                    contentDescription = item.category,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.productName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "ওজনঃ ${item.weight}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "৳${item.pricePerUnit.toInt()} প্রতি ইউনিট",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "৳${item.totalPrice.toInt()}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = { viewModel.decrementCartItem(item) },
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                            .size(24.dp)
                                            .testTag("cart_dec_${item.id}")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(12.dp))
                                    }

                                    Text(
                                        text = item.quantity.toString(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )

                                    IconButton(
                                        onClick = { viewModel.incrementCartItem(item) },
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                            .size(24.dp)
                                            .testTag("cart_inc_${item.id}")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(12.dp))
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    IconButton(
                                        onClick = { viewModel.removeCartItem(item.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete item",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "সর্বমোট পণ্য মূল্যঃ", fontSize = 14.sp)
                        Text(text = "৳${subtotal.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "*ডেলিভারি চার্জ চেকআউট পেজে এরিয়া অনুযায়ী নির্ধারিত হবে (৳৭০/৳১৩০)।",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    Button(
                        onClick = { viewModel.navigateTo("checkout") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("checkout_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(text = "চেকআউট পেজে যান", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

// 11. Checkout Form Screen
@Composable
fun CheckoutScreen(viewModel: ShopViewModel) {
    val items by viewModel.cartItems.collectAsState()
    val subtotal = items.sumOf { it.totalPrice }

    val nameState by viewModel.checkoutName.collectAsState()
    val phoneState by viewModel.checkoutPhone.collectAsState()
    val addressState by viewModel.checkoutAddress.collectAsState()
    val areaState by viewModel.checkoutArea.collectAsState()
    val paymentState by viewModel.checkoutPaymentMethod.collectAsState()
    val isCheckingOut by viewModel.isCheckingOut.collectAsState()

    val deliveryCharge = if (areaState == "Inside Dhaka") 70.0 else 130.0
    val totalAmount = subtotal + deliveryCharge

    var showBkashDialog by remember { mutableStateOf(false) }
    var bkashPhone by remember { mutableStateOf("") }
    var bkashOtp by remember { mutableStateOf("") }
    var bkashOtpStep by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.navigateTo("cart") }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "অর্ডার চেকআউট",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "ডেলিভারি সংক্রান্ত তথ্যসমূহঃ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = nameState,
                        onValueChange = { viewModel.updateCheckoutFields(it, phoneState, addressState, areaState, paymentState) },
                        label = { Text("আপনার নাম (যেমন: আনিস রহমান)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_name_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = phoneState,
                        onValueChange = { viewModel.updateCheckoutFields(nameState, it, addressState, areaState, paymentState) },
                        label = { Text("মোবাইল নম্বর (যেমন: 017xxxxxxxx)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_phone_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = addressState,
                        onValueChange = { viewModel.updateCheckoutFields(nameState, phoneState, it, areaState, paymentState) },
                        label = { Text("বিস্তারিত ঠিকানা (বাড়ি/ফ্ল্যাট, রোড, এলাকা)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .testTag("checkout_address_input"),
                        maxLines = 3
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ডেলিভারি এরিয়া নির্বাচন করুনঃ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable {
                                    viewModel.updateCheckoutFields(nameState, phoneState, addressState, "Inside Dhaka", paymentState)
                                }
                                .weight(1f)
                        ) {
                            RadioButton(
                                selected = areaState == "Inside Dhaka",
                                onClick = {
                                    viewModel.updateCheckoutFields(nameState, phoneState, addressState, "Inside Dhaka", paymentState)
                                }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(text = "ঢাকার ভেতরে", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(text = "৳৭০ (১-২ দিন)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable {
                                    viewModel.updateCheckoutFields(nameState, phoneState, addressState, "Outside Dhaka", paymentState)
                                }
                                .weight(1f)
                        ) {
                            RadioButton(
                                selected = areaState == "Outside Dhaka",
                                onClick = {
                                    viewModel.updateCheckoutFields(nameState, phoneState, addressState, "Outside Dhaka", paymentState)
                                }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(text = "ঢাকার বাইরে", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(text = "৳১৩০ (৩-৫ দিন)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "পেমেন্ট মাধ্যম বেছে নিনঃ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.updateCheckoutFields(nameState, phoneState, addressState, areaState, "COD")
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(selected = paymentState == "COD", onClick = {
                            viewModel.updateCheckoutFields(nameState, phoneState, addressState, areaState, "COD")
                        })
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(imageVector = Icons.Default.Payments, contentDescription = "COD", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "ক্যাশ অন ডেলিভারি (হাতে পেয়ে মূল্য পরিশোধ)", fontSize = 13.sp)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.updateCheckoutFields(nameState, phoneState, addressState, areaState, "bKash")
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(selected = paymentState == "bKash", onClick = {
                            viewModel.updateCheckoutFields(nameState, phoneState, addressState, areaState, "bKash")
                        })
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(imageVector = Icons.Default.MobileFriendly, contentDescription = "bKash", tint = Color(0xFFE2125D))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "বিকাশ পেমেন্ট (নিরাপদ অনলাইন পেমেন্ট)", fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "বিলিং বিবরণীঃ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "মুল্য সাবটোটালঃ", fontSize = 13.sp)
                        Text(text = "৳${subtotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "ডেলিভারি চার্জঃ", fontSize = 13.sp)
                        Text(text = "৳${deliveryCharge.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "মোট পরিশোধযোগ্য মূল্যঃ", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "৳${totalAmount.toInt()}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val isFormValid = nameState.isNotBlank() && phoneState.isNotBlank() && addressState.isNotBlank()

                    Button(
                        onClick = {
                            if (paymentState == "bKash") {
                                showBkashDialog = true
                            } else {
                                viewModel.submitCheckout()
                            }
                        },
                        enabled = isFormValid && !isCheckingOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("place_order_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        if (isCheckingOut) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                text = if (paymentState == "bKash") "বিকাশে পেমেন্ট করুন" else "হ্যাঁ, অর্ডার কনফার্ম করুন",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    if (!isFormValid) {
                        Text(
                            text = "*দয়া করে নাম, মোবাইল নম্বর এবং ঠিকানা সঠিকভাবে পূরণ করুন।",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (showBkashDialog) {
        Dialog(onDismissRequest = { showBkashDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE2125D)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = " bKash Payment ",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFE2125D),
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    Text(
                        text = "মার্চেন্টঃ চাল পাঠাও (Chal Pathao)",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "মোট পেমেন্টঃ ৳${totalAmount.toInt()}",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    if (!bkashOtpStep) {
                        Text(
                            text = "আপনার বিকাশ একাউন্ট নাম্বার দিনঃ",
                            color = Color.White,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )

                        OutlinedTextField(
                            value = bkashPhone,
                            onValueChange = { bkashPhone = it },
                            placeholder = { Text("018xxxxxxxx", color = Color.Gray) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bkash_phone_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (bkashPhone.length >= 11) {
                                    bkashOtpStep = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("পরবর্তী ধাপ", color = Color.White)
                        }
                    } else {
                        Text(
                            text = "আমরা আপনার নাম্বারে একটি ভেরিফিকেশন কোড (OTP) পাঠিয়েছি। এটি এখানে দিনঃ",
                            color = Color.White,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )

                        OutlinedTextField(
                            value = bkashOtp,
                            onValueChange = { bkashOtp = it },
                            placeholder = { Text("123456", color = Color.Gray) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bkash_otp_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (bkashOtp.length >= 4) {
                                    showBkashDialog = false
                                    bkashOtpStep = false
                                    viewModel.submitCheckout()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("অর্ডার সম্পন্ন করুন", color = Color.White)
                        }
                    }

                    TextButton(onClick = { showBkashDialog = false }) {
                        Text("বাতিল করুন", color = Color.White, textDecoration = TextDecoration.Underline)
                    }
                }
            }
        }
    }
}

// 12. Order Success Confirmation screen
@Composable
fun OrderSuccessScreen(viewModel: ShopViewModel) {
    val lastId by viewModel.lastPlacedOrderId.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(100.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "সফল অর্ডার",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "আলহামদুলিল্লাহ, আপনার অর্ডারটি সঠিকভাবে গ্রহণ করা হয়েছে!",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "আপনার ট্র্যাক অর্ডার আইডিঃ",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = lastId ?: "CP-CODE",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "(অর্ডার ট্র্যাকিং করার জন্য এই আইডিটি কপি করে রাখুন)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "আমাদের ডেলিভারি টিম শীঘ্রই আপনার সাথে মোবাইলে যোগাযোগ করবে। যেকোনো তথ্যের জন্য WhatsApp বা ফোন করে আমাদের সাপোর্ট সেন্টারে যোগাযোগ করুন।",
            textAlign = TextAlign.Center,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = {
                    viewModel.resetOrderSuccess()
                    viewModel.navigateTo("home")
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "আরো কেনাকাটা করুন")
            }

            Button(
                onClick = {
                    lastId?.let {
                        viewModel.updateTrackQuery(it)
                        viewModel.trackOrder()
                    }
                    viewModel.resetOrderSuccess()
                    viewModel.navigateTo("track_order")
                },
                modifier = Modifier
                    .weight(1.2f)
                    .testTag("go_track_order_button"),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "অর্ডার ট্র্যাক করুন", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 13. Order Tracking Tab Screen
@Composable
fun TrackOrderScreen(viewModel: ShopViewModel) {
    val query by viewModel.trackOrderIdQuery.collectAsState()
    val trackedOrder by viewModel.trackedOrder.collectAsState()
    val trackError by viewModel.trackError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocalShipping,
                contentDescription = "অর্ডার ট্র্যাকিং",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "অর্ডার ট্র্যাক করুন",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "আপনার অর্ডার ট্র্যাক করতে আইডি নাম্বারটি লিখুনঃ",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { viewModel.updateTrackQuery(it) },
                        placeholder = { Text("যেমন: CP-1234") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("track_phone_input_field"),
                        singleLine = true
                    )

                    Button(
                        onClick = { viewModel.trackOrder() },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("track_search_submit")
                    ) {
                        Text(text = "খুঁজুন", fontWeight = FontWeight.Bold)
                    }
                }

                trackError?.let { err ->
                    Text(text = err, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(
            visible = trackedOrder != null,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut()
        ) {
            trackedOrder?.let { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "অর্ডার আইডিঃ ${order.orderId}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                color = when (order.status) {
                                    "ডেলিভারি সম্পন্ন" -> Color(0xFF2E7D32)
                                    "অন-দ্য-ওয়ে" -> MaterialTheme.colorScheme.secondary
                                    "প্রসেসিং" -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.error
                                },
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = order.status,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        TimelineStepper(currentStatus = order.status)

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Text(text = "গ্রাহকের নামঃ ${order.customerName}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(text = "ডেলিভারি ঠিকানাঃ ${order.deliveryAddress}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "ডেলিভারি এরিয়াঃ ${order.deliveryArea}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "পেমেন্ট মাধ্যমঃ ${order.paymentMethod}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Text(text = "পণ্য বিবরণীঃ", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = order.itemsSummary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "মোট বিল (ডেলিভারিসহ)ঃ", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(text = "৳${order.totalAmount.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

// 14. Progress Stepper timeline
@Composable
fun TimelineStepper(currentStatus: String) {
    val statuses = listOf("পেন্ডিং", "প্রসেসিং", "অন-দ্য-ওয়ে", "ডেলিভারি সম্পন্ন")
    val currentIndex = statuses.indexOf(currentStatus).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        statuses.forEachIndexed { idx, label ->
            val isCompleted = idx <= currentIndex
            val color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = color,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (idx < currentIndex) {
                            Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(16.dp))
                        } else {
                            Text(text = (idx + 1).toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Column {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = if (idx == currentIndex) FontWeight.Bold else FontWeight.Normal,
                        color = if (idx == currentIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val sub = when (label) {
                        "পেন্ডিং" -> "আমরা আপনার অর্ডার আইডিটি পেয়েছি"
                        "প্রসেসিং" -> "আপনার পণ্যগুলো গুদামে প্যাকিং ও বাছাই করা হচ্ছে"
                        "অন-দ্য-ওয়ে" -> "আমাদের ডেলিভারি হিরো আপনার পণ্য নিয়ে বের হয়েছে"
                        "ডেলিভারি সম্পন্ন" -> "আপনার কাছে পণ্য সফলভাবে হস্তান্তর করা হয়েছে"
                        else -> ""
                    }
                    Text(text = sub, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                }
            }
        }
    }
}

// 15. Info Helpful Screen (About Us, FAQs, Footer)
@Composable
fun InfoScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.HelpCenter,
                    contentDescription = "সহায়তা কেন্দ্র",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "তথ্য ও সাহায্য কেন্দ্র",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            Text(
                text = "সাধারণ জিজ্ঞাসাসমূহ (FAQ)ঃ",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            FAQItem(
                q = "১. চাল পাঠাও কি নিজে ডেলিভারি দেয়?",
                a = "হ্যাঁ, আমরা নিজস্ব ডেলিভারি এজেন্টের মাধ্যমে সরাসরি পণ্য আপনাদের কাছে পৌঁছে দেই। তাই চালের বস্তা বা ভারি পণ্য নিয়ে আপনাদের কোনো চিন্তা করতে হবে না।"
            )
        }

        item {
            FAQItem(
                q = "২. ডেলিভারি পেতে কতদিন সময় লাগে?",
                a = "ঢাকার ভেতরে সাধারণত ২৪ থেকে ৪৮ ঘণ্টার মধ্যে ডেলিভারি সম্পন্ন হয়। ঢাকার বাইরে ৩ থেকে ৫ কার্যদিবস সময় লাগতে পারে।"
            )
        }

        item {
            FAQItem(
                q = "৩. আমি কিভাবে পেমেন্ট করবো?",
                a = "আপনারা ক্যাশ অন ডেলিভারি (পণ্য পেয়ে টাকা পরিশোধ) করতে পারবেন। এছাড়াও বিকাশ বা নগদের মতো বিশ্বস্ত মোবাইল ব্যাংকিংয়ের মাধ্যমে পেমেন্ট করতে পারবেন।"
            )
        }

        item {
            FAQItem(
                q = "৪. পণ্য পছন্দ না হলে বা সমস্যা থাকলে কি করবো?",
                a = "ডেলিভারি গ্রহণের সময় সম্পূর্ণ পণ্য চেক করে নিবেন। কোনো সমস্যা থাকলে হিরোকে তাৎক্ষণিক ফেরত দিতে পারবেন অথবা আমাদের কাস্টমার ফোন নম্বরে (০১৭০০৬৬৯৯৮৮) যোগাযোগ করবেন।"
            )
        }

        item {
            Text(
                text = "আমাদের সম্পর্কেঃ",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "আমাদের পথচলা",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "'চাল পাঠাও' মূলত নিরাপদ ও ১০০% অর্গানিক খাদ্যপণ্য সরবরাহের একটি বিশ্বস্ত প্ল্যাটফর্ম। আমাদের মূল লক্ষ্য হলো কৃষকের খামার ও গুদাম থেকে সরাসরি খাঁটি পণ্য গ্রাহকদের দ্বারে পৌঁছে দিয়ে সুস্থ সমাজ নির্মাণে অংশ নেওয়া। আমরা প্রধানত বাসমতি, চিনিগুঁড়া সহ বিভিন্ন জাতের প্রিমিয়াম চাল, গাওয়া ঘি, সুন্দরবনের প্রাকৃতিক মধু এবং খাঁটি মসলা সহজ মূল্যে সরবরাহ করি।",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "শর্তাবলী ও নীতিমালাঃ",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "১. পেমেন্ট শর্তঃ অনলাইনে পেমেন্ট বা ক্যাশ অন ডেলিভারি দুটোই সমর্থিত।\n২. রিটার্ন পলিসিঃ পণ্য সামগ্রী ওজনের সময় কোনো ত্রুটি থাকলে ২৪ ঘণ্টার মধ্যে জানাতে হবে।\n৩. ডেলিভারি চার্জঃ এলাকা ভিত্তিক ডেলিভারি চার্জ প্রযোজ্য যা বিলিং পেজে যুক্ত করা হয়।",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "চাল পাঠাও কন্টাক্ট ইনফরমেশন", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(text = "হটলাইনঃ ০১৭০০-৬৬৯৯৮৮", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = "ইমেইলঃ contact@chalpathao.com", fontSize = 12.sp)
                    Text(text = "ঠিকানাঃ বাড়ি নং ৪২, রোড নং ৭, ধানমন্ডি, ঢাকা", fontSize = 11.sp, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "© ২০২৬ চাল পাঠাও। সর্বস্বত্ব সংরক্ষিত।", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                }
            }
        }
    }
}

@Composable
fun FAQItem(q: String, a: String) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = q,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = a,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ==========================================
// CART DRAWER AND FLOATING CART COMPONENTS
// ==========================================

@Composable
fun FloatingCartButton(
    itemCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        FloatingActionButton(
            onClick = onClick,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape,
            modifier = Modifier
                .size(56.dp)
                .testTag("floating_cart_button")
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "Open Cart Drawer",
                modifier = Modifier.size(24.dp)
            )
        }

        if (itemCount > 0) {
            Badge(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-2).dp, y = 2.dp)
            ) {
                Text(
                    text = itemCount.toString(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CartDrawerOverlay(
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    val isOpen by viewModel.isCartDrawerOpen.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val subtotal = cartItems.sumOf { it.totalPrice }

    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(
                    onClick = { viewModel.closeCartDrawer() },
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                )
        ) {
            var contentVisible by remember { mutableStateOf(false) }
            LaunchedEffect(isOpen) {
                contentVisible = isOpen
            }

            AnimatedVisibility(
                visible = contentVisible,
                enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.85f)
                    .widthIn(max = 400.dp)
                    .align(Alignment.CenterEnd)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(enabled = false) {}
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "শপিং কার্ট",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "আমার শপিং কার্ট",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            IconButton(
                                onClick = { viewModel.closeCartDrawer() },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("close_cart_drawer")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Cart Drawer",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        if (cartItems.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RemoveShoppingCart,
                                    contentDescription = "Empty Cart",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(72.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "আপনার কার্টটি ফাঁকা!",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "নতুন খাঁটি পণ্য যোগ করতে শপ ব্রাউজ করুন।",
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = { viewModel.closeCartDrawer() },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text(text = "কেনাকাটা শুরু করুন", fontSize = 14.sp)
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(cartItems, key = { it.id }) { item ->
                                    DrawerCartItemRow(item = item, viewModel = viewModel)
                                }
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                ),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "মোট আইটেমঃ",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${cartItems.sumOf { it.quantity }} টি",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "সর্বমোট মূল্যঃ",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "৳${subtotal.toInt()}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Button(
                                        onClick = {
                                            viewModel.navigateTo("checkout")
                                            viewModel.closeCartDrawer()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("drawer_checkout_button"),
                                        shape = RoundedCornerShape(24.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingCart,
                                            contentDescription = "Checkout",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "অর্ডার চেকআউট করুন",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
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

@Composable
fun DrawerCartItemRow(
    item: CartItem,
    viewModel: ShopViewModel
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.category == "চাল") Icons.Default.RiceBowl else Icons.Default.ShoppingBag,
                    contentDescription = item.category,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.productName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = "${item.weight} • ৳${item.pricePerUnit.toInt()}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "৳${item.totalPrice.toInt()}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.decrementCartItem(item) },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), CircleShape)
                            .size(20.dp)
                            .testTag("drawer_cart_dec_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Decrease",
                            modifier = Modifier.size(10.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = item.quantity.toString(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(
                        onClick = { viewModel.incrementCartItem(item) },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), CircleShape)
                            .size(20.dp)
                            .testTag("drawer_cart_inc_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase",
                            modifier = Modifier.size(10.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.removeCartItem(item.id) },
                    modifier = Modifier
                        .size(20.dp)
                        .testTag("drawer_cart_remove_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
