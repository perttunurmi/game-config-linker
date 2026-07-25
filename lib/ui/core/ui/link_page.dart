import 'package:fluent_ui/fluent_ui.dart';

class LinkPage extends StatefulWidget {
  const LinkPage({super.key});

  @override
  State<LinkPage> createState() => _LinkPage();
}

class _LinkPage extends State<LinkPage> {
  String help = '''Select your main account and the game you'd like to link the configurations for.

A new backup will be automatically created.''';

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisAlignment: .start,
      children: [
        Padding(
          padding: .all(12),
          child: Text(softWrap: true, textAlign: .start, help),
        ),
        Spacer(flex: 1),
        Expanded(
          flex: 10,
          child: Column(
            children: [
              Padding(padding: .symmetric(vertical: 12)),
              DropDownButton(items: []),
              Padding(padding: .symmetric(vertical: 12)),
              DropDownButton(items: []),
              Padding(padding: .symmetric(vertical: 12)),
            ],
          ),
        ),
      ],
    );
  }
}
