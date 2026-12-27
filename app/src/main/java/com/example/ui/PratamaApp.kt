package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.export.QuotePdfGenerator
import com.example.export.QuoteSharer
import com.example.ui.calculator.CalculatorScreen
import com.example.ui.components.QuoteSummarySheet
import com.example.ui.components.WorkshopSettingsSheet
import com.example.ui.history.HistoryScreen
import com.example.ui.prices.PricesScreen
import com.example.ui.theme.PratamaTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PratamaApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSummarySheet by remember { mutableStateOf(false) }
    var showWorkshopSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.snackbar.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back handler on non-home tabs returns to Calculator tab
    BackHandler(enabled = state.activeTab != AppTab.CALCULATOR) {
        viewModel.selectTab(AppTab.CALCULATOR)
    }

    val navItems = listOf(
        Triple(AppTab.CALCULATOR, stringResource(R.string.nav_calculator), Pair(Icons.Rounded.Calculate, Icons.Outlined.Calculate)),
        Triple(AppTab.HISTORY, stringResource(R.string.nav_history), Pair(Icons.Rounded.History, Icons.Outlined.History)),
        Triple(AppTab.PRICES, stringResource(R.string.nav_prices), Pair(Icons.Rounded.Sell, Icons.Outlined.Sell))
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpanded = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isExpanded) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    navItems.forEach { (tab, label, icons) ->
                        val selected = state.activeTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) icons.first else icons.second,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        title = {
                            val titleText = when (state.activeTab) {
                                AppTab.CALCULATOR -> state.workshopSettings.businessName
                                AppTab.HISTORY -> "Riwayat Penawaran"
                                AppTab.PRICES -> "Daftar Harga & Bahan"
                            }
                            val logoPreviewPainter = if (LocalInspectionMode.current) {
                                painterResource(R.drawable.ic_pratama_logo)
                            } else null
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = R.drawable.ic_pratama_logo,
                                    contentDescription = "Logo Pratama Print",
                                    placeholder = logoPreviewPainter,
                                    error = logoPreviewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = titleText,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
                            if (state.activeTab == AppTab.CALCULATOR) {
                                IconButton(
                                    onClick = { viewModel.resetDraft() },
                                    modifier = Modifier.testTag("topbar_reset_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = stringResource(R.string.cd_reset_draft)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showWorkshopSheet = true },
                                modifier = Modifier.testTag("topbar_workshop_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = stringResource(R.string.cd_workshop_profile),
                                    tint = PratamaTheme.accents.cyan
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            navItems.forEach { (tab, label, icons) ->
                                val selected = state.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = if (isExpanded) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                    }

                    when (state.activeTab) {
                        AppTab.CALCULATOR -> CalculatorScreen(
                            state = state,
                            onSelectProduct = viewModel::selectProduct,
                            onUpdateDraft = viewModel::updateDraft,
                            onToggleMaterial = viewModel::toggleMaterial,
                            onManualQtyChange = viewModel::updateMaterialManualQty,
                            onOpenSummarySheet = { showSummarySheet = true },
                            onQuickSave = { showSummarySheet = true },
                            isTwoPane = isExpanded,
                            modifier = contentModifier
                        )

                        AppTab.HISTORY -> HistoryScreen(
                            quotations = state.quotations,
                            onEdit = { viewModel.loadQuotationIntoCalculator(it, asDuplicate = false) },
                            onDuplicate = { viewModel.loadQuotationIntoCalculator(it, asDuplicate = true) },
                            onUpdateStatus = viewModel::updateQuotationStatus,
                            onDelete = viewModel::deleteQuotation,
                            onShareText = { entity, includeInternal ->
                                val msg = QuoteSharer.buildTextFromEntity(entity, state.workshopSettings, includeInternal)
                                QuoteSharer.sharePlainText(context, "Penawaran ${entity.quoteNumber}", msg)
                            },
                            onShareWhatsApp = { entity, includeInternal ->
                                val msg = QuoteSharer.buildTextFromEntity(entity, state.workshopSettings, includeInternal)
                                QuoteSharer.shareToWhatsApp(context, entity.customerWhatsapp, msg)
                            },
                            onSharePdf = { entity, includeInternal ->
                                QuotePdfGenerator.generateAndShare(context, entity, state.workshopSettings, includeInternal)
                            },
                            modifier = contentModifier
                        )

                        AppTab.PRICES -> PricesScreen(
                            products = state.products,
                            materials = state.materials,
                            onSaveProduct = viewModel::saveProductPrice,
                            onDeleteProduct = viewModel::deleteProductPrice,
                            onResetProducts = viewModel::resetProductPrices,
                            onSaveMaterial = viewModel::saveMaterialPrice,
                            onDeleteMaterial = viewModel::deleteMaterialPrice,
                            onResetMaterials = viewModel::resetMaterialPrices,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    if (showSummarySheet) {
        QuoteSummarySheet(
            draft = state.draft,
            calc = state.calculation,
            onDismiss = { showSummarySheet = false },
            onSave = {
                viewModel.saveCurrentQuotation {
                    showSummarySheet = false
                }
            },
            onShareText = { includeInternal ->
                scope.launch {
                    val tempEntity = viewModel.buildTemporaryQuoteEntity()
                    val text = QuoteSharer.buildTextFromCalculation(
                        quoteNumber = tempEntity.quoteNumber,
                        draft = state.draft,
                        calc = state.calculation,
                        settings = state.workshopSettings,
                        includeInternalMargin = includeInternal
                    )
                    QuoteSharer.sharePlainText(context, "Penawaran ${tempEntity.quoteNumber}", text)
                }
            },
            onShareWhatsApp = { includeInternal ->
                scope.launch {
                    val tempEntity = viewModel.buildTemporaryQuoteEntity()
                    val text = QuoteSharer.buildTextFromCalculation(
                        quoteNumber = tempEntity.quoteNumber,
                        draft = state.draft,
                        calc = state.calculation,
                        settings = state.workshopSettings,
                        includeInternalMargin = includeInternal
                    )
                    QuoteSharer.shareToWhatsApp(context, state.draft.customerWhatsapp, text)
                }
            },
            onSharePdf = { includeInternal ->
                scope.launch {
                    val tempEntity = viewModel.buildTemporaryQuoteEntity()
                    QuotePdfGenerator.generateAndShare(
                        context = context,
                        entity = tempEntity,
                        settings = state.workshopSettings,
                        includeInternalCost = includeInternal
                    )
                }
            }
        )
    }

    if (showWorkshopSheet) {
        WorkshopSettingsSheet(
            currentSettings = state.workshopSettings,
            onDismiss = { showWorkshopSheet = false },
            onSave = { updated ->
                viewModel.saveWorkshopSettings(updated)
                showWorkshopSheet = false
            }
        )
    }
}
