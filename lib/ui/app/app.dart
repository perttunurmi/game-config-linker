import 'package:fluent_ui/fluent_ui.dart';
import 'package:game_config_linker/ui/app/app_viewmodel.dart';
import 'package:game_config_linker/ui/app/title_bar.dart';
import 'package:game_config_linker/ui/core/themes/color.dart';
import 'package:game_config_linker/ui/home_page/home.dart';
import 'package:game_config_linker/ui/link_page/link.dart';
import 'package:game_config_linker/ui/settings_page/settings.dart';

class App extends StatefulWidget {
  const App({super.key});

  @override
  State<App> createState() => _AppState();
}

class _AppState extends State<App> {
  late final AppViewmodel _viewModel;

  @override
  void initState() {
    _viewModel = AppViewmodel();
    super.initState();
  }

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  ListenableBuilder navPane() {
    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) => NavigationView(
        titleBar: AppTitleBar(appTitle: 'Config Manager'),
        pane: NavigationPane(
          displayMode: PaneDisplayMode.compact,
          selected: _viewModel.selectedPage,
          onChanged: (i) => _viewModel.setSelectedPage(i),
          items: [
            PaneItem(
              title: Text('Home'),
              icon: WindowsIcon(WindowsIcons.home),
              trailing: Padding(padding: .symmetric(horizontal: 8), child: Text('See what\'s new')),
              body: HomePage(),
            ),
            PaneItemSeparator(thickness: 2),
            PaneItem(
              title: Text('Link'),
              icon: WindowsIcon(WindowsIcons.switch_user),
              trailing: Padding(
                padding: .symmetric(horizontal: 8),
                child: Text('Link your configs'),
              ),
              body: LinkPage(),
            ),
          ],
          footerItems: <PaneItem>[
            PaneItem(
              title: Text('Settings'),
              icon: WindowsIcon(WindowsIcons.settings),
              trailing: Text(''),
              body: SettingsPage(),
            ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return FluentApp(
      debugShowCheckedModeBanner: false,
      showPerformanceOverlay: false,
      showSemanticsDebugger: false,
      title: 'Config Manager',
      themeMode: ThemeMode.system,
      theme: getLightTheme(),
      darkTheme: getDarkTheme(),
      home: navPane(),
    );
  }
}

List<NavigationPaneItem> getPaneItems() => <NavigationPaneItem>[];
List<NavigationPaneItem> getFooterItems() => <NavigationPaneItem>[];
