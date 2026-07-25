import 'package:fluent_ui/fluent_ui.dart';

class NavigationDrawerPanel extends StatelessWidget {
  const NavigationDrawerPanel({super.key});

  @override
  Widget build(BuildContext context) {
    return NavigationView();
  }
}

class _NavigationBodyItem extends StatelessWidget {
  const _NavigationBodyItem({super.key});

  @override
  Widget build(BuildContext context) {
    return Text('test');
  }
}
