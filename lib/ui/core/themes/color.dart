import 'package:fluent_ui/fluent_ui.dart';

FluentThemeData getDarkTheme() => FluentThemeData(
  brightness: Brightness.dark,
  visualDensity: VisualDensity.comfortable,
  accentColor: Colors.blue,
  typography: Typography.fromBrightness(brightness: Brightness.dark),
);

FluentThemeData getLightTheme() => FluentThemeData(
  brightness: Brightness.light,
  visualDensity: VisualDensity.comfortable,
  accentColor: Colors.blue,
  typography: Typography.fromBrightness(brightness: Brightness.light),
);
