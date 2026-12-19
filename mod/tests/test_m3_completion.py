"""Regression tests for the final M3 navigation, palette, loading and notes wiring."""
import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]


def read(relative):
    return (ROOT / relative).read_text(encoding="utf-8")


class M3CompletionTest(unittest.TestCase):
    def test_web_dock_has_four_connected_tabs_and_expanding_active_segment(self):
        source = read("mod/049-settings-webview.sh")
        self.assertIn("Главная", source)
        self.assertIn("Удалённые", source)
        self.assertIn("Внешний вид", source)
        self.assertIn("Архив", source)
        self.assertIn("flex-grow: 1.55", source)
        self.assertIn("cubic-bezier(0.34, 1.56, 0.64, 1)", source)
        self.assertIn("positionDockPill(idx)", source)

    def test_initial_dark_m3_palette_is_material_and_theme_aware(self):
        source = read("mod/049-settings-webview.sh")
        self.assertIn("--bg: #121318", source)
        self.assertIn("--accent: #6750A4", source)
        self.assertIn("bg: '#121318'", source)
        self.assertIn("state.m3eAccent || col.hex", source)

    def test_native_home_has_two_icon_routes_and_press_feedback(self):
        home = read("mod/java/TelegyouHomeFragment.java")
        self.assertIn("Открыть каталог иконок", home)
        self.assertIn("Вернуть классическую иконку", home)
        self.assertIn("TelegyouUi.press(row)", home)

    def test_all_indeterminate_radial_loaders_switch_to_m3_geometry(self):
        source = read("mod/105-m3-morphing-progress.sh")
        self.assertIn("TelegyouExpressive.design() && noProgress", source)
        self.assertIn("drawTelegyouMorph", source)
        self.assertIn("TelegyouExpressive.palette().primary", source)
        self.assertIn("telegyouMorphPaint.setColor(paint.getColor())", source)
        self.assertIn("M3 Expressive geometric morph", source)
        self.assertIn("CircularProgressDrawable", source)
        self.assertIn("TelegyouExpressive.design()", source)

    def test_no_circular_spinner_added_for_catalog_loading(self):
        loader = read("mod/java/TelegyouM3LoadingView.java")
        gifts = read("mod/java/TelegyouVisualGiftsFragment.java")
        archive = read("mod/java/TelegyouArchiveFragment.java")
        banner = read("mod/java/TelegyouBannerFragment.java")
        self.assertNotIn("ProgressBar", loader)
        self.assertIn("Path path", loader)
        self.assertIn("NotificationCenter.starGiftsLoaded", gifts)
        self.assertIn("new TelegyouM3LoadingView(c)", gifts)
        self.assertIn("new TelegyouM3LoadingView(c)", archive)
        self.assertIn("new TelegyouM3LoadingView(c)", banner)

    def test_release_notes_have_single_native_source_for_manual_and_startup(self):
        notes = read("mod/java/TelegyouReleaseNotes.java")
        settings = read("mod/java/TelegyouSettingsFragment.java")
        html_patch = read("mod/100-v23-local-polish.sh")
        self.assertIn("showIfNeeded(Activity activity)", notes)
        self.assertIn("show(Activity activity)", notes)
        self.assertIn("TelegyouReleaseNotes.show(getParentActivity())", settings)
        self.assertIn("nativeOpen(\\'whatsnew\\')", html_patch)
        self.assertIn("# Remove legacy WebView-specific modal", html_patch)


if __name__ == "__main__":
    unittest.main()
