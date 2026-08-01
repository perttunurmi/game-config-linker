class LinkService {
  final String source;
  List<String> targets = const <String>[];

  LinkService(this.source, this.targets);

  void addLink(String linkTarget) {
    targets.add(linkTarget);
  }

  void addLinks(List<String> linkTargets) {
    linkTargets.addAll(linkTargets);
  }

  void link(String target) {
    throw UnimplementedError;
  }

  void makeLinks() {
    for (String target in targets) {
      link(target);
    }
  }

  void removeLink(String target) {
    throw UnimplementedError;
  }

  void removeLinks() {
    for (var target in targets) {
      removeLink(target);
    }
  }
}
