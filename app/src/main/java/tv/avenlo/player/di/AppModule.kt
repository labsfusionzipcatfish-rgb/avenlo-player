package tv.avenlo.player.di

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import tv.avenlo.player.core.companion.CompanionController
import tv.avenlo.player.core.i18n.LocaleStore
import tv.avenlo.player.features.customize.CustomizeItemsViewModel
import tv.avenlo.player.features.customize.CustomizeViewModel
import tv.avenlo.player.features.downloads.DownloadsViewModel
import tv.avenlo.player.features.epg.EpgViewModel
import tv.avenlo.player.features.home.HomeViewModel
import tv.avenlo.player.features.live.LiveViewModel
import tv.avenlo.player.features.movies.MovieViewModel
import tv.avenlo.player.features.profiles.ProfileGateSessionViewModel
import tv.avenlo.player.features.profiles.ProfilesViewModel
import tv.avenlo.player.features.search.SearchViewModel
import tv.avenlo.player.features.series.SeriesViewModel
import tv.avenlo.player.features.settings.BackupViewModel
import tv.avenlo.player.features.settings.DeleteSubtitlesViewModel
import tv.avenlo.player.features.settings.EpgSourcesViewModel
import tv.avenlo.player.features.settings.HomeSettingsViewModel
import tv.avenlo.player.features.settings.LanguageSettingsViewModel
import tv.avenlo.player.features.settings.OpenSubtitlesViewModel
import tv.avenlo.player.features.settings.SettingsViewModel
import tv.avenlo.player.features.settings.data.SettingsRepository
import tv.avenlo.player.features.setup.SetupViewModel
import tv.avenlo.player.features.shell.ShellViewModel
import tv.avenlo.player.features.subtitles.SubtitleSearchViewModel

/**
 * Root Koin module. Each feature will contribute its own bindings as the app grows;
 * for now this wires settings persistence and the shell view model.
 *
 * ViewModels are bound with `viewModelOf(::X)` constructor references, never positional `get()`
 * lists: with 15-23 parameters, a positional list only has to *count* right, so inserting or
 * reordering two same-typed parameters would silently swap two dependencies at runtime with no
 * compile error and no Koin error. A constructor reference binds by the declared constructor, so
 * reordering is safe and a missing binding fails immediately, naming the type.
 */
val appModule = module {
    // The single locale authority (SharedPreferences-backed; see LocaleStore). Registered first so the
    // SettingsRepository binding below resolves it. The same instance observes the in-process StateFlow
    // for the picker and the named non-Compose renderers.
    single { LocaleStore.from(androidContext()) }
    single { SettingsRepository(androidContext(), get()) }
    // Remote (companion) add-source LAN server — one shared instance for Setup + Settings.
    single { CompanionController(androidContext(), get()) }

    viewModelOf(::ShellViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::SetupViewModel)
    // Takes a Context first; Koin resolves it from androidContext().
    viewModelOf(::LiveViewModel)
    viewModelOf(::MovieViewModel)
    viewModelOf(::SeriesViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::ProfilesViewModel)
    // Activity-scoped session state for the profile gate (configuration-only retention, no saved
    // state — see ProfileGateSessionViewModel).
    viewModelOf(::ProfileGateSessionViewModel)
    // 24 constructor parameters — past the highest arity Koin's `*Of` DSL generates, so this one
    // binding stays explicit. Named arguments give it the same guarantee viewModelOf gives the rest:
    // reordering the constructor is safe, and adding a parameter is a compile error here, not a
    // silently mis-wired dependency at runtime.
    viewModel {
        SettingsViewModel(
            profileDao = get(),
            sourceDao = get(),
            sourceRepository = get(),
            settings = get(),
            connectivity = get(),
            epgDao = get(),
            importFinalizer = get(),
            channelDao = get(),
            categoryDao = get(),
            customizationStore = get(),
            movieDao = get(),
            seriesDao = get(),
            historyDao = get(),
            progressDao = get(),
            epgRepository = get(),
            epgSourceStore = get(),
            launcherIntegrationRepository = get(),
            catalogSyncScheduler = get(),
            okHttpClient = get(),
            metadataProvider = get(),
            metadataRepository = get(),
            metadataBudget = get(),
            stalkerAuth = get(),
            stalkerClient = get(),
            xtreamClient = get(),
            companion = get(),
            vodEngineStore = get(),
            playbackPrefs = get(),
        )
    }
    viewModelOf(::HomeSettingsViewModel)
    viewModelOf(::LanguageSettingsViewModel)
    viewModelOf(::OpenSubtitlesViewModel)
    viewModelOf(::DeleteSubtitlesViewModel)
    viewModelOf(::SubtitleSearchViewModel)
    viewModelOf(::DownloadsViewModel)
    viewModelOf(::EpgViewModel)
    viewModelOf(::CustomizeViewModel)
    viewModelOf(::CustomizeItemsViewModel)
    viewModelOf(::BackupViewModel)
    viewModelOf(::EpgSourcesViewModel)
}
