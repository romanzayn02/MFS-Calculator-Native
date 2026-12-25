package com.fincalc.nativeapp

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

private enum class FocusedBlock { CUSTOM_RATE, CASH_OUT, SEND_MONEY }

private data class PresetChip(
  val label: String,
  val isCustom: Boolean = false
)

private data class SocialItem(
  val key: String,
  val label: String,
  val drawableRes: Int,
  val url: String
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun FinCalcScreen(
  settings: AppSettings,
  onSettingsChange: (AppSettings) -> Unit,
  onExitApp: () -> Unit
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val scrollState = rememberScrollState()
  val density = LocalDensity.current
  val imeBottomPx = WindowInsets.ime.getBottom(density)
  val extraBottomPx = with(density) { 16.dp.toPx() }

  var activeProvider by remember { mutableStateOf(MfsProvider.BKASH) }
  val selectedChips = remember {
    mutableStateMapOf(
      MfsProvider.BKASH to 0,
      MfsProvider.NAGAD to 0,
      MfsProvider.ROCKET to 0
    )
  }
  val customRateText = remember {
    mutableStateMapOf(
      MfsProvider.BKASH to "",
      MfsProvider.NAGAD to "",
      MfsProvider.ROCKET to ""
    )
  }
  val cashOutText = remember {
    mutableStateMapOf(
      MfsProvider.BKASH to "",
      MfsProvider.NAGAD to "",
      MfsProvider.ROCKET to ""
    )
  }
  val sendMoneyText = remember {
    mutableStateMapOf(
      MfsProvider.BKASH to "",
      MfsProvider.NAGAD to "",
      MfsProvider.ROCKET to ""
    )
  }
  val exactModes = remember {
    mutableStateMapOf(
      MfsProvider.BKASH to false,
      MfsProvider.NAGAD to false,
      MfsProvider.ROCKET to false
    )
  }

  var showSettingsDialog by remember { mutableStateOf(false) }
  var showExitDialog by remember { mutableStateOf(false) }
  var toastMessage by remember { mutableStateOf<String?>(null) }
  var toastToken by remember { mutableIntStateOf(0) }

  LaunchedEffect(toastToken) {
    if (toastToken > 0) {
      delay(1200)
      toastMessage = null
    }
  }

  BackHandler(enabled = true) {
    when {
      showExitDialog -> showExitDialog = false
      showSettingsDialog -> showSettingsDialog = false
      else -> showExitDialog = true
    }
  }

  val theme = AppThemes.paletteFor(settings.themeId)
  val targetAccent = AppThemes.accentFor(activeProvider, theme.isDark)
  val animatedSurface by animateColorAsState(theme.surface, tween(350), label = "surface")
  val animatedPrimary by animateColorAsState(targetAccent.primary, tween(300), label = "primary")
  val animatedContainer by animateColorAsState(targetAccent.primaryContainer, tween(300), label = "container")
  val animatedOnContainer by animateColorAsState(targetAccent.onPrimaryContainer, tween(300), label = "onContainer")

  val chipsForProvider = when (activeProvider) {
    MfsProvider.BKASH -> listOf(PresetChip("Standard"), PresetChip("Priyo"), PresetChip("Custom", isCustom = true))
    MfsProvider.NAGAD -> listOf(PresetChip("USSD"), PresetChip("App"), PresetChip("Custom", isCustom = true))
    MfsProvider.ROCKET -> listOf(PresetChip("General"), PresetChip("Salary"), PresetChip("Custom", isCustom = true))
  }

  val chipIndex = selectedChips[activeProvider] ?: 0
  val isCustomSelected = chipIndex == 2

  val activeRatePerThousand: Double = when (activeProvider) {
    MfsProvider.BKASH -> when (chipIndex) {
      0 -> settings.bkashStandard
      1 -> settings.bkashPriyo
      else -> customRateText[MfsProvider.BKASH]?.toDoubleOrNull()?.takeIf { it >= 0.0 } ?: 0.0
    }
    MfsProvider.NAGAD -> when (chipIndex) {
      0 -> settings.nagadUssd
      1 -> settings.nagadApp
      else -> customRateText[MfsProvider.NAGAD]?.toDoubleOrNull()?.takeIf { it >= 0.0 } ?: 0.0
    }
    MfsProvider.ROCKET -> when (chipIndex) {
      0 -> settings.rocketGeneral
      1 -> settings.rocketSalary
      else -> customRateText[MfsProvider.ROCKET]?.toDoubleOrNull()?.takeIf { it >= 0.0 } ?: 0.0
    }
  }

  val cashOutAmount = cashOutText[activeProvider]?.toDoubleOrNull() ?: 0.0
  val sendMoneyAmount = sendMoneyText[activeProvider]?.toDoubleOrNull() ?: 0.0
  val isExactMax = exactModes[activeProvider] ?: false

  val cashOutResult = FeeCalculator.calculateCashOut(cashOutAmount, activeRatePerThousand)
  val reverseResult = FeeCalculator.calculateReverse(sendMoneyAmount, activeRatePerThousand, isExactMax)

  val customBringIntoView = remember { BringIntoViewRequester() }
  val cashOutBringIntoView = remember { BringIntoViewRequester() }
  val sendMoneyBringIntoView = remember { BringIntoViewRequester() }

  var focusedBlock by remember { mutableStateOf<FocusedBlock?>(null) }
  var customBlockSize by remember { mutableStateOf(IntSize.Zero) }
  var cashOutBlockSize by remember { mutableStateOf(IntSize.Zero) }
  var sendMoneyBlockSize by remember { mutableStateOf(IntSize.Zero) }

  LaunchedEffect(focusedBlock, imeBottomPx) {
    val block = focusedBlock ?: return@LaunchedEffect
    if (imeBottomPx <= 0) return@LaunchedEffect
    delay(50)
    val (requester, size) = when (block) {
      FocusedBlock.CUSTOM_RATE -> customBringIntoView to customBlockSize
      FocusedBlock.CASH_OUT -> cashOutBringIntoView to cashOutBlockSize
      FocusedBlock.SEND_MONEY -> sendMoneyBringIntoView to sendMoneyBlockSize
    }
    val rect = if (size.height > 0 && size.width > 0) {
      Rect(0f, 0f, size.width.toFloat(), size.height.toFloat() + extraBottomPx)
    } else {
      null
    }
    requester.bringIntoView(rect)
  }

  val socialItems = remember(settings) {
    listOf(
      SocialItem("facebook", "Facebook", R.drawable.ic_social_facebook, FeeCalculator.sanitizeHttpUrl(settings.facebook)),
      SocialItem("whatsapp", "WhatsApp", R.drawable.ic_social_whatsapp, FeeCalculator.sanitizeHttpUrl(settings.whatsapp)),
      SocialItem("messenger", "Messenger", R.drawable.ic_social_messenger, FeeCalculator.sanitizeHttpUrl(settings.messenger)),
      SocialItem("instagram", "Instagram", R.drawable.ic_social_instagram, FeeCalculator.sanitizeHttpUrl(settings.instagram)),
      SocialItem("x", "X", R.drawable.ic_social_x, FeeCalculator.sanitizeHttpUrl(settings.x)),
      SocialItem("telegram", "Telegram", R.drawable.ic_social_telegram, FeeCalculator.sanitizeHttpUrl(settings.telegram)),
      SocialItem("linkedin", "LinkedIn", R.drawable.ic_social_linkedin, FeeCalculator.sanitizeHttpUrl(settings.linkedin))
    ).filter { it.url.isNotEmpty() }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(animatedSurface)
      .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.ime))
  ) {
    Column(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(
          top = 12.dp,
          bottom = if (imeBottomPx > 0) 40.dp else 24.dp,
          start = 20.dp,
          end = 20.dp
        )
    ) {
      // Top Bar
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(36.dp)
      ) {
        IconButton(
          onClick = {
            focusManager.clearFocus()
            val nextTheme = settings.themeId.next()
            onSettingsChange(settings.copy(themeId = nextTheme))
            toastMessage = nextTheme.displayName
            toastToken += 1
          },
          modifier = Modifier
            .align(Alignment.CenterStart)
            .size(36.dp)
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_palette),
            contentDescription = "Switch Theme",
            tint = theme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
          )
        }

        Text(
          text = "CREATED BY ROMAN ZAYN",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp,
          color = theme.onSurface.copy(alpha = 0.4f),
          modifier = Modifier.align(Alignment.Center)
        )

        IconButton(
          onClick = {
            focusManager.clearFocus()
            showSettingsDialog = true
          },
          modifier = Modifier
            .align(Alignment.CenterEnd)
            .size(36.dp)
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_settings),
            contentDescription = "Settings",
            tint = theme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // 3-Tab Pill Switcher with Spring Sliding Indicator
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .height(44.dp)
          .clip(RoundedCornerShape(50))
          .background(theme.surfaceVariant)
          .padding(4.dp)
      ) {
        val tabWidth = maxWidth / 3f
        val indicatorOffset by animateDpAsState(
          targetValue = tabWidth * activeProvider.ordinal,
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
          ),
          label = "tabOffset"
        )

        Box(
          modifier = Modifier
            .offset(x = indicatorOffset)
            .width(tabWidth)
            .fillMaxHeight()
            .shadow(2.dp, RoundedCornerShape(50), ambientColor = Color.Black.copy(alpha = 0.14f))
            .clip(RoundedCornerShape(50))
            .background(theme.tabPillBg)
        )

        Row(modifier = Modifier.fillMaxSize()) {
          MfsProvider.entries.forEach { provider ->
            val isSelected = provider == activeProvider
            val textColor by animateColorAsState(
              if (isSelected) animatedPrimary else theme.onSurfaceVariant,
              tween(250),
              label = "tabText"
            )
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .clickable {
                  focusManager.clearFocus()
                  activeProvider = provider
                },
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = provider.label,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = textColor
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Preset Chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        chipsForProvider.forEachIndexed { index, chip ->
          val active = index == chipIndex
          val chipBg by animateColorAsState(
            if (active) animatedPrimary else theme.surfaceVariant,
            tween(220),
            label = "chipBg"
          )
          val chipText by animateColorAsState(
            if (active) Color.White else theme.onSurfaceVariant,
            tween(220),
            label = "chipText"
          )
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(chipBg)
              .clickable { selectedChips[activeProvider] = index }
              .padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            AnimatedVisibility(visible = active) {
              Row {
                Text(
                  text = "✓",
                  color = Color.White,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(6.dp))
              }
            }
            Text(
              text = chip.label,
              color = chipText,
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Custom Rate Per 1,000 Input
      AnimatedVisibility(
        visible = isCustomSelected,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { customBlockSize = it }
            .bringIntoViewRequester(customBringIntoView)
            .padding(bottom = 14.dp)
        ) {
          FloatingAmountField(
            value = customRateText[activeProvider] ?: "",
            onValueChange = { customRateText[activeProvider] = filterDecimalInput(it) },
            label = "Rate per 1,000 (হাজারে টাকা)",
            suffix = "৳",
            primaryColor = animatedPrimary,
            theme = theme,
            onFocusChange = { focused ->
              if (focused) focusedBlock = FocusedBlock.CUSTOM_RATE
              else if (focusedBlock == FocusedBlock.CUSTOM_RATE) focusedBlock = null
            },
            onDone = { focusManager.clearFocus() }
          )
        }
      }

      // Cash Out Block
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .onSizeChanged { cashOutBlockSize = it }
          .bringIntoViewRequester(cashOutBringIntoView)
      ) {
        Text(
          text = "CASH OUT",
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = 0.5.sp,
          color = theme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        FloatingAmountField(
          value = cashOutText[activeProvider] ?: "",
          onValueChange = { cashOutText[activeProvider] = filterDecimalInput(it) },
          label = "Amount to Withdraw",
          suffix = "৳",
          primaryColor = animatedPrimary,
          theme = theme,
          onFocusChange = { focused ->
            if (focused) focusedBlock = FocusedBlock.CASH_OUT
            else if (focusedBlock == FocusedBlock.CASH_OUT) focusedBlock = null
          },
          onDone = { focusManager.clearFocus() }
        )
        Spacer(modifier = Modifier.height(8.dp))
        ResultCard(
          leftLabel = "FEE",
          leftValue = FeeCalculator.formatMoney(cashOutResult.fee),
          rightLabel = "TOTAL DEDUCTED",
          rightValue = FeeCalculator.formatMoney(cashOutResult.finalAmount),
          containerColor = animatedContainer,
          contentColor = animatedOnContainer,
          stripeColor = theme.resultStripe
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Send Money / Reverse Cash Out Block
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .onSizeChanged { sendMoneyBlockSize = it }
          .bringIntoViewRequester(sendMoneyBringIntoView)
      ) {
        Text(
          text = "SEND MONEY",
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = 0.5.sp,
          color = theme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        FloatingAmountField(
          value = sendMoneyText[activeProvider] ?: "",
          onValueChange = { sendMoneyText[activeProvider] = filterDecimalInput(it) },
          label = "Wallet Balance",
          suffix = "৳",
          primaryColor = animatedPrimary,
          theme = theme,
          onFocusChange = { focused ->
            if (focused) focusedBlock = FocusedBlock.SEND_MONEY
            else if (focusedBlock == FocusedBlock.SEND_MONEY) focusedBlock = null
          },
          onDone = { focusManager.clearFocus() }
        )
        Spacer(modifier = Modifier.height(8.dp))
        ResultCard(
          leftLabel = "FEE",
          leftValue = FeeCalculator.formatMoney(reverseResult.fee),
          rightLabel = "RECEIVER GETS",
          rightValue = FeeCalculator.formatMoney(reverseResult.finalAmount),
          containerColor = theme.surfaceVariant,
          contentColor = theme.onSurface,
          stripeColor = Color.Transparent,
          modeToggle = {
            val btnBg = if (isExactMax) theme.onSurface else Color.Transparent
            val btnText = if (isExactMax) theme.surfaceVariant else theme.onSurface
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(btnBg)
                .then(
                  if (isExactMax) Modifier
                  else Modifier.border(1.dp, theme.onSurface.copy(alpha = 0.6f), RoundedCornerShape(50))
                )
                .clickable { exactModes[activeProvider] = !isExactMax }
                .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
              Text(
                text = if (isExactMax) "MAX" else "STANDARD",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                color = btnText
              )
            }
          }
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      val ratePrefix = if (isCustomSelected) "Custom Rate" else "Rate"
      Text(
        text = "$ratePrefix: ৳${FeeCalculator.formatMoney(activeRatePerThousand)} per 1,000 (${FeeCalculator.formatPercent(activeRatePerThousand)}%)",
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = theme.onSurfaceVariant.copy(alpha = 0.7f),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(16.dp))

      HorizontalDivider(
        modifier = Modifier.padding(vertical = 16.dp),
        color = theme.outline.copy(alpha = 0.25f)
      )

      // Footer
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          socialItems.forEach { item ->
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .then(
                  if (item.key == "x" && theme.xRing != Color.Transparent) {
                    Modifier.border(1.dp, theme.xRing, CircleShape)
                  } else {
                    Modifier
                  }
                )
                .clickable {
                  try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.url)).apply {
                      flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(intent)
                  } catch (_: Exception) {
                  }
                }
            ) {
              Image(
                painter = painterResource(item.drawableRes),
                contentDescription = item.label,
                modifier = Modifier.fillMaxSize()
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "CREATED BY ROMAN ZAYN",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.1.sp,
          color = theme.onSurface.copy(alpha = 0.4f)
        )
      }
    }

    // Floating Theme Toast Pill
    AnimatedVisibility(
      visible = toastMessage != null,
      enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
      exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 24.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = theme.onSurface,
        shadowElevation = 6.dp
      ) {
        Text(
          text = toastMessage ?: "",
          color = theme.surface,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
      }
    }
  }

  if (showSettingsDialog) {
    SettingsModalDialog(
      settings = settings,
      theme = theme,
      primaryColor = animatedPrimary,
      onSelectTheme = { newTheme ->
        onSettingsChange(settings.copy(themeId = newTheme))
      },
      onSave = { updated ->
        onSettingsChange(updated)
        showSettingsDialog = false
      },
      onDismiss = { showSettingsDialog = false }
    )
  }

  if (showExitDialog) {
    val dialogContainer = if (theme.isDark) Color(0xFF1C1F27) else theme.surface
    val dialogOutline = if (theme.isDark) Color(0xFF343A4A) else Color(0xFFD0D4DC)

    AlertDialog(
      onDismissRequest = { showExitDialog = false },
      shape = RoundedCornerShape(20.dp),
      containerColor = dialogContainer,
      icon = {
        Icon(
          painter = painterResource(R.drawable.ic_exit_app),
          contentDescription = "Exit Application",
          tint = animatedPrimary,
          modifier = Modifier.size(30.dp)
        )
      },
      title = {
        Text(
          text = "Exit MFS Calculator?",
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
          color = theme.onSurface
        )
      },
      text = {
        Text(
          text = "Are you sure you want to exit the application?",
          fontSize = 15.sp,
          color = theme.onSurfaceVariant,
          lineHeight = 22.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showExitDialog = false
            onExitApp()
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = animatedPrimary,
            contentColor = Color.White
          ),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(text = "Exit", fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = { showExitDialog = false },
          border = BorderStroke(1.dp, dialogOutline),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(
            text = "Cancel",
            color = theme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
          )
        }
      }
    )
  }
}

@Composable
private fun FloatingAmountField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  suffix: String,
  primaryColor: Color,
  theme: AppThemePalette,
  onFocusChange: (Boolean) -> Unit,
  onDone: () -> Unit
) {
  var isFocused by remember { mutableStateOf(false) }
  val isFloating = isFocused || value.isNotEmpty()

  val bgColor by animateColorAsState(
    if (isFocused) theme.surface else theme.surfaceVariant,
    tween(220),
    label = "fieldBg"
  )
  val borderColor by animateColorAsState(
    if (isFocused) primaryColor else Color.Transparent,
    tween(220),
    label = "fieldBorder"
  )
  val labelTop by animateDpAsState(
    if (isFloating) 7.dp else 19.dp,
    spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "labelTop"
  )
  val labelSize by animateFloatAsState(
    if (isFloating) 12f else 15f,
    tween(200),
    label = "labelSize"
  )

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(60.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(bgColor)
      .border(2.dp, borderColor, RoundedCornerShape(20.dp))
      .padding(horizontal = 16.dp)
  ) {
    Text(
      text = label,
      fontSize = labelSize.sp,
      fontWeight = if (isFloating) FontWeight.Bold else FontWeight.Medium,
      color = if (isFloating) primaryColor else theme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(top = labelTop)
    )

    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(top = 15.dp, bottom = 2.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
          fontSize = 22.sp,
          fontWeight = FontWeight.SemiBold,
          color = theme.onSurface
        ),
        cursorBrush = SolidColor(primaryColor),
        keyboardOptions = KeyboardOptions(
          keyboardType = KeyboardType.Decimal,
          imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier
          .weight(1f)
          .onFocusChanged { state ->
            isFocused = state.isFocused
            onFocusChange(state.isFocused)
          }
      )

      Text(
        text = suffix,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = theme.onSurfaceVariant,
        modifier = Modifier.padding(start = 8.dp)
      )
    }
  }
}

@Composable
private fun ResultCard(
  leftLabel: String,
  leftValue: String,
  rightLabel: String,
  rightValue: String,
  containerColor: Color,
  contentColor: Color,
  stripeColor: Color,
  modeToggle: (@Composable () -> Unit)? = null
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(containerColor)
      .drawBehind {
        if (stripeColor != Color.Transparent) {
          val step = 14.dp.toPx()
          val stroke = 5.dp.toPx()
          var x = -size.height
          while (x < size.width + size.height) {
            drawLine(
              color = stripeColor,
              start = Offset(x, size.height),
              end = Offset(x + size.height, 0f),
              strokeWidth = stroke
            )
            x += step
          }
        }
      }
      .padding(horizontal = 16.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column {
      Text(
        text = leftLabel,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = contentColor.copy(alpha = 0.8f)
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = leftValue,
        fontSize = 20.sp,
        fontWeight = FontWeight.ExtraBold,
        color = contentColor
      )
    }

    Column(horizontalAlignment = Alignment.End) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        if (modeToggle != null) {
          modeToggle()
        }
        Text(
          text = rightLabel,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = contentColor.copy(alpha = 0.8f)
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = rightValue,
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        color = contentColor
      )
    }
  }
}

@Composable
private fun SettingsModalDialog(
  settings: AppSettings,
  theme: AppThemePalette,
  primaryColor: Color,
  onSelectTheme: (AppThemeId) -> Unit,
  onSave: (AppSettings) -> Unit,
  onDismiss: () -> Unit
) {
  var bkashStd by remember { mutableStateOf(formatRateInput(settings.bkashStandard)) }
  var bkashPriyo by remember { mutableStateOf(formatRateInput(settings.bkashPriyo)) }
  var nagadUssd by remember { mutableStateOf(formatRateInput(settings.nagadUssd)) }
  var nagadApp by remember { mutableStateOf(formatRateInput(settings.nagadApp)) }
  var rocketGen by remember { mutableStateOf(formatRateInput(settings.rocketGeneral)) }
  var rocketSal by remember { mutableStateOf(formatRateInput(settings.rocketSalary)) }

  var fb by remember { mutableStateOf(settings.facebook) }
  var wa by remember { mutableStateOf(settings.whatsapp) }
  var msgr by remember { mutableStateOf(settings.messenger) }
  var ig by remember { mutableStateOf(settings.instagram) }
  var xUrl by remember { mutableStateOf(settings.x) }
  var tg by remember { mutableStateOf(settings.telegram) }
  var li by remember { mutableStateOf(settings.linkedin) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.9f)
        .widthIn(max = 400.dp)
        .heightIn(max = 640.dp)
        .border(1.dp, theme.outline, RoundedCornerShape(24.dp)),
      shape = RoundedCornerShape(24.dp),
      color = theme.surface,
      shadowElevation = 12.dp
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 18.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Configuration Settings",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = theme.onSurface
          )
          Text(
            text = "×",
            fontSize = 24.sp,
            color = theme.onSurfaceVariant,
            modifier = Modifier
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
              )
              .padding(horizontal = 4.dp)
          )
        }

        HorizontalDivider(color = theme.outline)

        Column(
          modifier = Modifier
            .weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
          SettingsSectionTitle("APP THEME", theme)
          Spacer(modifier = Modifier.height(12.dp))
          val allThemes = AppThemeId.entries
          for (rowStart in allThemes.indices step 2) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              for (col in 0..1) {
                val idx = rowStart + col
                if (idx < allThemes.size) {
                  val tId = allThemes[idx]
                  val palette = AppThemes.paletteFor(tId)
                  val isSelected = settings.themeId == tId
                  Row(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(14.dp))
                      .background(if (isSelected) theme.surface else theme.surfaceVariant)
                      .border(
                        width = 2.dp,
                        color = if (isSelected) primaryColor else Color.Transparent,
                        shape = RoundedCornerShape(14.dp)
                      )
                      .clickable { onSelectTheme(tId) }
                      .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                  ) {
                    Box(
                      modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(palette.swatchPreviewBg)
                        .border(1.dp, Color.Gray.copy(alpha = 0.35f), CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Box(
                        modifier = Modifier
                          .size(10.dp)
                          .clip(CircleShape)
                          .background(palette.swatchDotColor)
                      )
                    }
                    Text(
                      text = tId.displayName,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = theme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                }
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
          }

          Spacer(modifier = Modifier.height(14.dp))
          SettingsSectionTitle("RATES (৳ PER 1,000)", theme)
          Spacer(modifier = Modifier.height(12.dp))

          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SettingsInputField("bKash Standard", bkashStd, { bkashStd = filterDecimalInput(it) }, theme, primaryColor, KeyboardType.Decimal, Modifier.weight(1f))
            SettingsInputField("bKash Priyo", bkashPriyo, { bkashPriyo = filterDecimalInput(it) }, theme, primaryColor, KeyboardType.Decimal, Modifier.weight(1f))
          }
          Spacer(modifier = Modifier.height(12.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SettingsInputField("Nagad USSD", nagadUssd, { nagadUssd = filterDecimalInput(it) }, theme, primaryColor, KeyboardType.Decimal, Modifier.weight(1f))
            SettingsInputField("Nagad App", nagadApp, { nagadApp = filterDecimalInput(it) }, theme, primaryColor, KeyboardType.Decimal, Modifier.weight(1f))
          }
          Spacer(modifier = Modifier.height(12.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SettingsInputField("Rocket General", rocketGen, { rocketGen = filterDecimalInput(it) }, theme, primaryColor, KeyboardType.Decimal, Modifier.weight(1f))
            SettingsInputField("Rocket Salary", rocketSal, { rocketSal = filterDecimalInput(it) }, theme, primaryColor, KeyboardType.Decimal, Modifier.weight(1f))
          }

          Spacer(modifier = Modifier.height(22.dp))
          SettingsSectionTitle("SOCIAL LINKS", theme)
          Spacer(modifier = Modifier.height(12.dp))

          SettingsInputField("Facebook", fb, { fb = it }, theme, primaryColor, KeyboardType.Uri)
          Spacer(modifier = Modifier.height(10.dp))
          SettingsInputField("WhatsApp", wa, { wa = it }, theme, primaryColor, KeyboardType.Uri)
          Spacer(modifier = Modifier.height(10.dp))
          SettingsInputField("Messenger", msgr, { msgr = it }, theme, primaryColor, KeyboardType.Uri)
          Spacer(modifier = Modifier.height(10.dp))
          SettingsInputField("Instagram", ig, { ig = it }, theme, primaryColor, KeyboardType.Uri)
          Spacer(modifier = Modifier.height(10.dp))
          SettingsInputField("X (Twitter)", xUrl, { xUrl = it }, theme, primaryColor, KeyboardType.Uri)
          Spacer(modifier = Modifier.height(10.dp))
          SettingsInputField("Telegram", tg, { tg = it }, theme, primaryColor, KeyboardType.Uri)
          Spacer(modifier = Modifier.height(10.dp))
          SettingsInputField("LinkedIn", li, { li = it }, theme, primaryColor, KeyboardType.Uri)
        }

        HorizontalDivider(color = theme.outline)

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
          Button(
            onClick = {
              fun parseOr(text: String, fallback: Double): Double {
                val v = text.toDoubleOrNull()
                return if (v != null && v >= 0.0) v else fallback
              }
              onSave(
                settings.copy(
                  bkashStandard = parseOr(bkashStd, settings.bkashStandard),
                  bkashPriyo = parseOr(bkashPriyo, settings.bkashPriyo),
                  nagadUssd = parseOr(nagadUssd, settings.nagadUssd),
                  nagadApp = parseOr(nagadApp, settings.nagadApp),
                  rocketGeneral = parseOr(rocketGen, settings.rocketGeneral),
                  rocketSalary = parseOr(rocketSal, settings.rocketSalary),
                  facebook = FeeCalculator.sanitizeHttpUrl(fb),
                  whatsapp = FeeCalculator.sanitizeHttpUrl(wa),
                  messenger = FeeCalculator.sanitizeHttpUrl(msgr),
                  instagram = FeeCalculator.sanitizeHttpUrl(ig),
                  x = FeeCalculator.sanitizeHttpUrl(xUrl),
                  telegram = FeeCalculator.sanitizeHttpUrl(tg),
                  linkedin = FeeCalculator.sanitizeHttpUrl(li)
                )
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = primaryColor,
              contentColor = Color.White
            ),
            contentPadding = PaddingValues(0.dp)
          ) {
            Text(
              text = "Save Changes",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsSectionTitle(title: String, theme: AppThemePalette) {
  Text(
    text = title,
    fontSize = 13.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = 0.5.sp,
    color = theme.onSurfaceVariant
  )
}

@Composable
private fun SettingsInputField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  theme: AppThemePalette,
  primaryColor: Color,
  keyboardType: KeyboardType,
  modifier: Modifier = Modifier
) {
  var isFocused by remember { mutableStateOf(false) }
  Column(modifier = modifier.fillMaxWidth()) {
    Text(
      text = label,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      color = theme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(6.dp))
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      textStyle = TextStyle(
        fontSize = 14.sp,
        color = theme.onSurface
      ),
      cursorBrush = SolidColor(primaryColor),
      keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(if (isFocused) theme.surface else theme.surfaceVariant)
        .border(
          width = 2.dp,
          color = if (isFocused) primaryColor else Color.Transparent,
          shape = RoundedCornerShape(12.dp)
        )
        .onFocusChanged { isFocused = it.isFocused }
        .padding(12.dp)
    )
  }
}

private fun filterDecimalInput(raw: String): String {
  val sb = StringBuilder()
  var dotSeen = false
  for (ch in raw) {
    if (ch in '0'..'9') {
      sb.append(ch)
    } else if (ch == '.' && !dotSeen) {
      sb.append(ch)
      dotSeen = true
    }
  }
  return sb.toString()
}

private fun formatRateInput(value: Double): String {
  return if (value % 1.0 == 0.0) {
    value.toInt().toString()
  } else {
    value.toString()
  }
}
