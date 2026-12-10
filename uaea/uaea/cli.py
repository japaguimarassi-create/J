import argparse
import json
import sys

from .core import BundleError, pack, unpack, verify


def main():
    parser = argparse.ArgumentParser(prog="uaea", description="Create and validate portable UAEA task bundles")
    commands = parser.add_subparsers(dest="command", required=True)

    pack_parser = commands.add_parser("pack")
    pack_parser.add_argument("source")
    pack_parser.add_argument("output")
    pack_parser.add_argument("--task", required=True)
    pack_parser.add_argument("--source-uri")

    verify_parser = commands.add_parser("verify")
    verify_parser.add_argument("bundle")

    unpack_parser = commands.add_parser("unpack")
    unpack_parser.add_argument("bundle")
    unpack_parser.add_argument("destination")

    args = parser.parse_args()
    try:
        if args.command == "pack":
            result = pack(args.source, args.output, args.task, args.source_uri)
            print(json.dumps({"created": args.output, "bundle_id": result["bundle_id"], "files": len(result["files"])}, indent=2))
        elif args.command == "verify":
            result = verify(args.bundle)
            print(json.dumps({k: v for k, v in result.items() if k != "manifest"}, indent=2))
        else:
            result = unpack(args.bundle, args.destination)
            print(json.dumps({"extracted": args.destination, "bundle_id": result["bundle_id"], "files": result["files"]}, indent=2))
    except BundleError as exc:
        print(f"UAEA error: {exc}", file=sys.stderr)
        raise SystemExit(2)


if __name__ == "__main__":
    main()
