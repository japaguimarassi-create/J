# Isolated 12-hour no-op runner

This branch contains a lightweight runner environment. It does **not** open, read, copy, import, compile, inspect, or execute any user-supplied file.

## Files

- `runner.py`: Python heartbeat timer; default duration is 12 hours.
- `run.sh`: starts the timer using Python 3.
- `.gitignore`: excludes runtime logs and local stop marker.

## Run

From the repository root:

```sh
chmod +x sandbox/run.sh
./sandbox/run.sh
```

Or:

```sh
python3 sandbox/runner.py
```

Optional duration (seconds):

```sh
python3 sandbox/runner.py --seconds 43200
```

The process writes heartbeat timestamps to `sandbox/run.log`. Create an empty `sandbox/STOP` file to request a clean stop.

## Important limitation

This is only a timer/heartbeat process. It does not test or validate another file. Running, importing, compiling, or testing a file necessarily requires the runtime to read that file's contents. Do not place confidential files in this repository unless you intend to upload them to GitHub.
