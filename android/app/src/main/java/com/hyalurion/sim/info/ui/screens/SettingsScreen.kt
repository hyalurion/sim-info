package com.hyalurion.sim.info.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.runtime.mutableIntStateOf
import com.hyalurion.sim.info.R
import com.hyalurion.sim.info.data.ThemeManager
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun SettingsScreen(
    onThemeUpdated: (String) -> Unit = {},
    onLanguageUpdated: (String?) -> Unit = {},
    currentLanguageCode: String? = null,
    onNavigateToLicenses: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    
    val themeManager = remember { ThemeManager(context) }
    
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberLayerBackdrop()
    val backIcon = remember { MiuixIcons.Symbol.Back.toImageVector() }
    
    val languageOptions = listOf(
        stringResource(id = R.string.language_follow_system),
        stringResource(id = R.string.language_en),
        stringResource(id = R.string.language_ja),
        stringResource(id = R.string.language_zh_cn),
        stringResource(id = R.string.language_zh_tw),
    )
    
    val languageCodes = listOf(null, "en", "ja", "zh-CN", "zh-TW")

    var selectedLanguageIndex by remember {
        mutableIntStateOf(languageCodes.indexOf(currentLanguageCode).coerceAtLeast(0))
    }
    
    val themeOptions = listOf(
        stringResource(id = R.string.theme_auto),
        stringResource(id = R.string.theme_light),
        stringResource(id = R.string.theme_dark)
    )
    
    val themeCodes = listOf("auto", "light", "dark")
    
    val savedTheme = themeManager.getSavedTheme()
    val initialThemeIndex = themeCodes.indexOf(savedTheme).takeIf { it >= 0 } ?: 2
    
    var selectedThemeIndex by remember {
        mutableIntStateOf(initialThemeIndex)
    }
    
    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(id = R.string.tab_settings),
                largeTitle = stringResource(id = R.string.tab_settings),
                backdrop = backdrop,
                navigationIcon = {
                    GlassIconButton(onClick = onBack) {
                        Icon(
                            imageVector = backIcon,
                            contentDescription = "Back",
                            tint = MiuixTheme.colorScheme.onSurface
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MiuixTheme.colorScheme.surface)
            ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = paddingValues.calculateTopPadding(),
                start = 16.dp,
                end = 16.dp,
                bottom = 16.dp
            )
        ) {
            item {
                // Add a small space below largeTitle
                Spacer(modifier = Modifier.height(8.dp))
                
                SmallTitle(text = stringResource(id = R.string.general_settings_title))
                
                Card(
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    GlassDropdownPreference(
                        title = stringResource(id = R.string.language_settings),
                        items = languageOptions,
                        selectedIndex = selectedLanguageIndex,
                        backdrop = backdrop,
                        onSelectedIndexChange = { index ->
                            selectedLanguageIndex = index
                            val languageCode = languageCodes[index]
                            onLanguageUpdated(languageCode)
                            Toast.makeText(context, context.getString(R.string.language_switched, languageOptions[index]), Toast.LENGTH_SHORT).show()
                        }
                    )
                    GlassDropdownPreference(
                        title = stringResource(id = R.string.theme_settings),
                        items = themeOptions,
                        selectedIndex = selectedThemeIndex,
                        backdrop = backdrop,
                        onSelectedIndexChange = { index ->
                            selectedThemeIndex = index
                            val themeCode = themeCodes[index]
                            themeManager.saveTheme(themeCode)
                            onThemeUpdated(themeCode)
                            Toast.makeText(context, context.getString(R.string.theme_switched, themeOptions[index]), Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                
                SmallTitle(text = stringResource(id = R.string.legal_settings))

                Card(
                    modifier = Modifier.padding(bottom = 24.dp),
                    pressFeedbackType = top.yukonga.miuix.kmp.utils.PressFeedbackType.Sink,
                    showIndication = true,
                    onClick = onNavigateToLicenses,
                    insideMargin = androidx.compose.foundation.layout.PaddingValues(16.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        Text(
                            text = stringResource(id = R.string.open_source_licenses),
                            style = MiuixTheme.textStyles.body1,
                            color = MiuixTheme.colorScheme.primary
                        )
                    }
                }

                val packageInfo = remember {
                    try {
                        context.packageManager.getPackageInfo(context.packageName, 0)
                    } catch (_: PackageManager.NameNotFoundException) {
                        null
                    }
                }
                val versionName = packageInfo?.versionName ?: "unknown"
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp),
                    contentAlignment = androidx.compose.ui.Alignment.BottomCenter
                ) {
                    Text(
                        text = "v.$versionName",
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant
                    )
                }
            }
        }
            }
        }
    }
}
