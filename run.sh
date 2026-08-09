#!/usr/bin/env bash

set -euo pipefail

MODE="${1:-}"
INITIAL_MESSAGE="${2:-Hello}"

show_usage() {
  echo "Usage:"
  echo "  ./run.sh same [initial-message]"
  echo "  ./run.sh multi [initial-message]"
  echo
  echo "Examples:"
  echo "  ./run.sh same"
  echo "  ./run.sh same \"Hi\""
  echo "  ./run.sh multi"
  echo "  ./run.sh multi \"Hi\""
}

if [[ -z "$MODE" ]]; then
  show_usage
  exit 1
fi

echo "Compiling project..."
mvn clean compile

case "$MODE" in
  same)
    echo
    echo "Starting both players in the same Java process..."

    java -cp target/classes \
      com.faiaz.player.application.SameProcessMain \
      "$INITIAL_MESSAGE"
    ;;

  multi)
    echo
    echo "Starting Player-2 in a separate Java process..."

    java -cp target/classes \
      com.faiaz.player.multiprocess.Player2Process &

    PLAYER_2_PID=$!

    cleanup() {
      if kill -0 "$PLAYER_2_PID" 2>/dev/null; then
        echo "Stopping Player-2 process..."
        kill "$PLAYER_2_PID"
        wait "$PLAYER_2_PID" 2>/dev/null || true
      fi
    }

    trap cleanup EXIT INT TERM

    sleep 1

    echo "Starting Player-1 in a separate Java process..."

    java -cp target/classes \
      com.faiaz.player.multiprocess.Player1Process \
      "$INITIAL_MESSAGE"

    wait "$PLAYER_2_PID"
    trap - EXIT INT TERM
    ;;

  *)
    echo "Unknown mode: $MODE"
    echo
    show_usage
    exit 1
    ;;
esac