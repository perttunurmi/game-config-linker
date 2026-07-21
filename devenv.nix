{
  pkgs,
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
    "build" = {
      exec = "dart run build_runner watch";
    };

    "flutter-run" = {
      exec = "flutter run --pid-file /tmp/flutter.pid";
      after = [ "devenv:processes:build@started" ];
      ready = {
        exec = "cat /tmp/flutter.pid";
        initial_delay = 5;
        failure_threshold = 30;
      };
    };

    "reload" = {
      exec = "echo 'a file in ./src changed'";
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
