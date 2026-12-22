# Preserve line numbers for readable crash stack traces (with mapping.txt)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep ViewModel constructors instantiated via reflection by SavedStateViewModelFactory
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Keep Navigation Compose @Serializable routes
-keep,includedescriptorclasses class com.example.myflynote.ui.navigation.FlyNoteRoute { *; }
-keep,includedescriptorclasses class com.example.myflynote.ui.navigation.FlyNoteRoute$** { *; }

# Keep enums persisted by .name / valueOf() in startup.json and SavedStateHandle
-keep enum com.example.myflynote.model.StartupCase { *; }
-keep enum com.example.myflynote.data.FlyNoteStore$LaunchHistory { *; }
-keep enum com.example.myflynote.ui.navigation.StartupStep { *; }
-keep enum com.example.myflynote.ui.paywall.PaywallDialog { *; }
-keep enum com.example.myflynote.ui.home.HomeAction { *; }
-keep enum com.example.myflynote.ui.onboarding.IntroStage { *; }
