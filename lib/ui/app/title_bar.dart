import 'package:fluent_ui/fluent_ui.dart';

class AppTitleBar extends StatelessWidget {
  final String appTitle;

  const AppTitleBar({required this.appTitle, super.key});

  @override
  Widget build(BuildContext context) {
    return TitleBar(
      isBackButtonVisible: false,
      // endHeader: WindowsIcon(WindowsIcons.windows_insider),
    );
  }
}
