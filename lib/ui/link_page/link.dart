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
    return Acrylic(
      child: Column(
        mainAxisAlignment: .start,
        children: [
          Align(
            alignment: .topStart,
            child: Padding(
              padding: EdgeInsetsGeometry.all(16),
              child: Text('Link Account', style: FluentTheme.of(context).typography.display),
            ),
          ),
          Align(
            alignment: Alignment.topLeft,
            child: Padding(
              padding: .all(16),
              child: Text(
                softWrap: true,
                textAlign: .start,
                style: FluentTheme.of(context).typography.bodyLarge,
                help,
              ),
            ),
          ),
          Padding(padding: EdgeInsets.symmetric(vertical: 24)),
          Row(
            children: [
              Column(
                children: [
                  Align(
                    alignment: .topLeft,
                    child: Text(
                      'Select your main account',
                      style: FluentTheme.of(context).typography.bodyLarge,
                    ),
                  ),
                  Align(
                    alignment: Alignment.topLeft,
                    child: Padding(
                      padding: .all(8),
                      child: SizedBox(
                        height: 100,
                        width: 300,
                        child: Container(
                          decoration: BoxDecoration(
                            border: Border.all(color: Colors.blue, width: 2),
                          ),
                          child: ListView.builder(
                            shrinkWrap: true,
                            itemCount: 5,
                            itemBuilder: (context, index) {
                              return ListTile.selectable(
                                title: Text('Index: $index'),
                                selected: true,
                              );
                            },
                          ),
                        ),
                      ),
                    ),
                  ),
                ],
              ),
              Column(
                children: [
                  Align(
                    alignment: .topLeft,
                    child: Text(
                      'Select your your game',
                      style: FluentTheme.of(context).typography.bodyLarge,
                    ),
                  ),
                  Align(
                    alignment: Alignment.topLeft,
                    child: Padding(
                      padding: .all(8),
                      child: SizedBox(
                        height: 100,
                        width: 300,
                        child: Container(
                          decoration: BoxDecoration(
                            border: Border.all(color: Colors.blue, width: 2),
                          ),
                          child: ListView.builder(
                            shrinkWrap: true,
                            itemCount: 5,
                            itemBuilder: (context, index) {
                              return ListTile.selectable(
                                title: Text('Index: $index'),
                                selected: true,
                              );
                            },
                          ),
                        ),
                      ),
                    ),
                  ),
                ],
              ),
            ],
          ),
          Padding(padding: EdgeInsets.symmetric(vertical: 16)),
          Align(
            alignment: Alignment.topLeft,
            child: Padding(
              padding: const .symmetric(horizontal: 16),
              child: Button(onPressed: () {}, child: Text('test')),
            ),
          ),
        ],
      ),
    );
  }
}
