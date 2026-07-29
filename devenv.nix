{
  pkgs,
  config,
  ...
}:
{
  android = {
    enable = true;
    flutter.enable = true;
    ndk.enable = false;
    googleAPIs.enable = false;
    googleTVAddOns.enable = false;
    emulator.enable = false;
    systemImages.enable = false;
  };

  languages.dart = {
    enable = true;
    package = pkgs.dart;
  };

  packages = with pkgs; [
    git
    just
    entr
  ];

  processes = {
    "flutter-run" = {
      exec = "flutter run --pid-file /tmp/flutter.pid";
      ready = {
        exec = "cat /tmp/flutter.pid";
        initial_delay = 5;
        failure_threshold = 30;
      };
    };

    "flutter_reload" = {
      cwd = "${config.git.root}";
      exec = ''
        while sleep 0.5; do
          find ./lib ./example -name '*.dart' | entr -pndzc kill -s USR1 $(cat /tmp/flutter.pid)
        done
      '';
      after = [ "devenv:processes:flutter-run@ready" ];
    };
  };

  tasks = {
    "clean:tmp" = {
      exec = "rm -r /tmp/flutter_tools*";
      after = [ "devenv:processes:flutter-run@completed" ];
    };
  };

  # See full reference at https://devenv.sh/reference/options/
}
