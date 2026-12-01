#!/usr/bin/env python3
from __future__ import annotations

import argparse
import json
import math
import random
import statistics
import sys
from collections import defaultdict
from datetime import datetime, timezone
from pathlib import Path

VARIANTS = ("conversation", "programming", "reasoning")
DIFFICULTIES = {"foundation", "intermediate", "advanced", "expert", "adversarial"}
PASSING_RATING = 7
SCORE_STEP = 0.001
ELITE_COUNT = 8
POPULATION_SIZE = 64
CROSSOVER_COUNT = 32
MUTATION_COUNT = 16
DIVERSITY_COUNT = 8
MUTATION_LEVELS = (0.005, 0.01, 0.02)


def atomic_json(path: Path, payload: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    temporary = path.with_name(path.name + ".tmp")
    temporary.write_text(json.dumps(payload, indent=2, ensure_ascii=False, allow_nan=False) + "\n", encoding="utf-8")
    temporary.replace(path)


def load_jsonl(path: Path) -> list[dict]:
    records = []
    with path.open("r", encoding="utf-8") as stream:
        for line_number, line in enumerate(stream, 1):
            if not line.strip():
                continue
            try:
                record = json.loads(line)
            except json.JSONDecodeError as exc:
                raise ValueError(f"invalid JSON on line {line_number}: {exc}") from exc
            if not isinstance(record, dict):
                raise ValueError(f"line {line_number} must contain a JSON object")
            records.append(record)
    if not records:
        raise ValueError("answer file is empty")
    return records


def normalized_rating(record: dict) -> float:
    if "ratings" in record:
        ratings = record["ratings"]
        if not isinstance(ratings, list) or len(ratings) < 3:
            raise ValueError("ratings must contain at least three independent scores")
        if any(not isinstance(value, int) or isinstance(value, bool) or value < 1 or value > 10 for value in ratings):
            raise ValueError("every evaluator rating must be an integer from 1 to 10")
        return float(statistics.median(ratings))
    value = record.get("rating")
    if not isinstance(value, int) or isinstance(value, bool) or value < 1 or value > 10:
        raise ValueError("rating must be an integer from 1 to 10, or supply at least three ratings")
    return float(value)


def score_records(
    records: list[dict],
    expected_candidates: int | None = None,
    expected_questions: int | None = None,
) -> dict:
    grouped = defaultdict(dict)
    generations = set()
    for index, record in enumerate(records, 1):
        variant = record.get("variant")
        if variant not in VARIANTS:
            raise ValueError(f"record {index}: invalid variant")
        generation = record.get("generation")
        if not isinstance(generation, int) or isinstance(generation, bool) or generation < 1:
            raise ValueError(f"record {index}: generation must be a positive integer")
        generations.add(generation)
        agent_id = record.get("agent_id")
        question_id = record.get("question_id")
        if not isinstance(agent_id, str) or not agent_id.strip():
            raise ValueError(f"record {index}: agent_id is required")
        if not isinstance(question_id, str) or not question_id.strip():
            raise ValueError(f"record {index}: question_id is required")
        difficulty = record.get("difficulty")
        if difficulty is not None and difficulty not in DIFFICULTIES:
            raise ValueError(f"record {index}: invalid difficulty")
        objective_pass = record.get("objective_pass")
        if objective_pass is not None and not isinstance(objective_pass, bool):
            raise ValueError(f"record {index}: objective_pass must be boolean or null")
        rating = normalized_rating(record)
        key = (variant, agent_id)
        if question_id in grouped[key]:
            raise ValueError(f"duplicate response: {variant}/{agent_id}/{question_id}")
        grouped[key][question_id] = {
            "rating": rating,
            "objective_pass": objective_pass,
            "difficulty": difficulty,
        }

    if len(generations) != 1:
        raise ValueError("one scoring file must contain exactly one generation")
    generation = generations.pop()
    by_variant = defaultdict(list)
    for (variant, agent_id), answers in grouped.items():
        by_variant[variant].append((agent_id, answers))

    variants = {}
    for variant in VARIANTS:
        candidates = by_variant.get(variant, [])
        if not candidates:
            continue
        if expected_candidates is not None and len(candidates) != expected_candidates:
            raise ValueError(f"{variant}: expected {expected_candidates} candidates, found {len(candidates)}")
        question_sets = [set(answers) for _, answers in candidates]
        common_question_ids = question_sets[0]
        if expected_questions is not None and len(common_question_ids) != expected_questions:
            raise ValueError(
                f"{variant}: expected {expected_questions} cumulative questions per candidate, "
                f"found {len(common_question_ids)}"
            )
        for agent_id, question_set in zip((item[0] for item in candidates), question_sets):
            if question_set != common_question_ids:
                raise ValueError(f"{variant}/{agent_id}: incomplete or unbalanced question set")
        ranking = []
        for agent_id, answers in candidates:
            grades = [item["rating"] for item in answers.values()]
            approvals = sum(value >= PASSING_RATING for value in grades)
            losses = len(grades) - approvals
            score = round((approvals - losses) * SCORE_STEP, 3)
            approval_rate = approvals / len(grades)
            average_rating = sum(grades) / len(grades)
            objective_values = [
                item["objective_pass"]
                for item in answers.values()
                if item["objective_pass"] is not None
            ]
            objective_rate = (
                sum(1 for value in objective_values if value) / len(objective_values)
                if objective_values else approval_rate
            )
            fitness = 0.50 * approval_rate + 0.25 * (average_rating / 10.0) + 0.25 * objective_rate
            ranking.append({
                "agent_id": agent_id,
                "questions_answered": len(grades),
                "approved": approvals,
                "rejected": losses,
                "approval_rate": round(approval_rate, 6),
                "average_rating": round(average_rating, 4),
                "objective_pass_rate": round(objective_rate, 6) if objective_values else None,
                "official_score": score,
                "fitness": round(fitness, 8),
            })
        ranking.sort(
            key=lambda item: (
                item["fitness"],
                item["official_score"],
                item["average_rating"],
                item["agent_id"],
            ),
            reverse=True,
        )
        for rank, item in enumerate(ranking, 1):
            item["rank"] = rank
        variants[variant] = {
            "candidate_count": len(ranking),
            "question_count_per_candidate": len(common_question_ids),
            "question_ids": sorted(common_question_ids),
            "ranking": ranking,
        }

    return {
        "schema_version": 1,
        "generated_at_utc": datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z"),
        "generation": generation,
        "scoring": {
            "rating_scale": [1, 10],
            "passing_rating": PASSING_RATING,
            "score_step": SCORE_STEP,
            "fitness_weights": {
                "approval_rate": 0.50,
                "average_rating": 0.25,
                "objective_pass_rate": 0.25,
            },
        },
        "variants": variants,
    }


def command_score(args) -> None:
    ranking = score_records(
        load_jsonl(Path(args.input).resolve(strict=True)),
        args.expected_candidates,
        args.expected_questions,
    )
    atomic_json(Path(args.output).resolve(), ranking)
    print(json.dumps({
        "status": "scored",
        "generation": ranking["generation"],
        "variants": {
            variant: {
                "candidates": data["candidate_count"],
                "questions_per_candidate": data["question_count_per_candidate"],
                "winner": data["ranking"][0]["agent_id"],
                "winner_fitness": data["ranking"][0]["fitness"],
            }
            for variant, data in ranking["variants"].items()
        },
        "output": str(Path(args.output).resolve()),
    }, indent=2))


def load_ranking(path: Path) -> dict:
    try:
        ranking = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise ValueError(f"cannot read ranking: {exc}") from exc
    if ranking.get("schema_version") != 1 or not isinstance(ranking.get("variants"), dict):
        raise ValueError("unsupported ranking document")
    for variant, data in ranking["variants"].items():
        if variant not in VARIANTS or not isinstance(data.get("ranking"), list):
            raise ValueError(f"invalid ranking section: {variant}")
    return ranking


def command_select(args) -> None:
    ranking = load_ranking(Path(args.ranking).resolve(strict=True))
    selected = {}
    for variant, data in ranking["variants"].items():
        rows = data["ranking"]
        if len(rows) < args.survivors:
            raise ValueError(f"{variant}: not enough candidates for {args.survivors} survivors")
        selected[variant] = [
            {"agent_id": item["agent_id"], "rank": item["rank"], "fitness": item["fitness"]}
            for item in rows[:args.survivors]
        ]
    result = {
        "schema_version": 1,
        "generation": ranking["generation"],
        "survivor_count_per_variant": args.survivors,
        "selected": selected,
    }
    atomic_json(Path(args.output).resolve(), result)
    print(json.dumps({
        "status": "selected",
        "generation": ranking["generation"],
        "survivors_per_variant": args.survivors,
        "output": str(Path(args.output).resolve()),
    }, indent=2))


def weighted_parent(rng: random.Random, elite: list[dict]) -> dict:
    weights = list(range(len(elite), 0, -1))
    return rng.choices(elite, weights=weights, k=1)[0]


def command_plan_initial(args) -> None:
    rng = random.Random(args.seed)
    generation = args.generation
    if generation < 1:
        raise ValueError("initial generation must be at least 1")
    population = {}
    for variant in VARIANTS:
        prefix = {"conversation": "C", "programming": "P", "reasoning": "R"}[variant]
        entries = []
        for index in range(1, POPULATION_SIZE + 1):
            entries.append({
                "agent_id": f"{prefix}-G{generation:03d}-I{index:03d}",
                "variant": variant,
                "generation": generation,
                "operation": "fresh_adapter",
                "parent_ids": [],
                "adapter_seed": rng.randrange(0, 2**31),
                "base_model_reused": True,
                "trainable_adapter_independent": True,
            })
        population[variant] = entries
    result = {
        "schema_version": 1,
        "created_at_utc": datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z"),
        "generation": generation,
        "seed": args.seed,
        "population_size_per_variant": POPULATION_SIZE,
        "total_candidates": POPULATION_SIZE * len(VARIANTS),
        "variants": population,
        "note": "Initialization plan only; it does not instantiate adapters or train model weights.",
    }
    atomic_json(Path(args.output).resolve(), result)
    print(json.dumps({
        "status": "initial_population_planned",
        "generation": generation,
        "population_per_variant": POPULATION_SIZE,
        "total_candidates": result["total_candidates"],
        "output": str(Path(args.output).resolve()),
    }, indent=2))


def command_plan_next(args) -> None:
    ranking = load_ranking(Path(args.ranking).resolve(strict=True))
    if set(ranking["variants"]) != set(VARIANTS):
        raise ValueError("breeding requires rankings for conversation, programming and reasoning")
    next_generation = args.next_generation or (ranking["generation"] + 1)
    if next_generation <= ranking["generation"]:
        raise ValueError("next generation must be greater than the ranked generation")
    rng = random.Random(args.seed)
    population = {}
    for variant, data in ranking["variants"].items():
        elite = data["ranking"][:ELITE_COUNT]
        if len(elite) < ELITE_COUNT:
            raise ValueError(f"{variant}: requires at least {ELITE_COUNT} fully evaluated parents")
        if data.get("candidate_count") != ELITE_COUNT or data.get("question_count_per_candidate") != 1000:
            raise ValueError(f"{variant}: breeding requires exactly 8 finalists that completed all 1,000 questions")
        prefix = {"conversation": "C", "programming": "P", "reasoning": "R"}[variant]
        entries = []
        for index, parent in enumerate(elite, 1):
            entries.append({
                "agent_id": f"{prefix}-G{next_generation:03d}-E{index:02d}",
                "variant": variant,
                "generation": next_generation,
                "operation": "elite_carryover",
                "parent_ids": [parent["agent_id"]],
                "source_checkpoint_immutable": True,
            })
        for index in range(1, CROSSOVER_COUNT + 1):
            first = weighted_parent(rng, elite)
            second = weighted_parent(rng, elite)
            while second["agent_id"] == first["agent_id"]:
                second = weighted_parent(rng, elite)
            entries.append({
                "agent_id": f"{prefix}-G{next_generation:03d}-X{index:02d}",
                "variant": variant,
                "generation": next_generation,
                "operation": "crossover",
                "parent_ids": [first["agent_id"], second["agent_id"]],
                "merge_space": "adapter_delta",
                "same_variant_only": True,
            })
        for index in range(1, MUTATION_COUNT + 1):
            parent = weighted_parent(rng, elite)
            level = MUTATION_LEVELS[(index - 1) % len(MUTATION_LEVELS)]
            entries.append({
                "agent_id": f"{prefix}-G{next_generation:03d}-M{index:02d}",
                "variant": variant,
                "generation": next_generation,
                "operation": "mutation",
                "parent_ids": [parent["agent_id"]],
                "mutation_relative_adapter_norm": level,
                "requires_regression_gate": True,
            })
        for index in range(1, DIVERSITY_COUNT + 1):
            entries.append({
                "agent_id": f"{prefix}-G{next_generation:03d}-D{index:02d}",
                "variant": variant,
                "generation": next_generation,
                "operation": "fresh_adapter",
                "parent_ids": [],
                "base_model_reused": True,
            })
        if len(entries) != POPULATION_SIZE:
            raise RuntimeError(f"{variant}: next generation population is not exactly {POPULATION_SIZE}")
        population[variant] = entries

    result = {
        "schema_version": 1,
        "created_at_utc": datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z"),
        "source_generation": ranking["generation"],
        "generation": next_generation,
        "seed": args.seed,
        "population_size_per_variant": POPULATION_SIZE,
        "total_candidates": POPULATION_SIZE * len(population),
        "variants": population,
        "note": "This is a lineage and initialization plan. It does not perform tensor crossover, mutation, training or evaluation.",
    }
    atomic_json(Path(args.output).resolve(), result)
    print(json.dumps({
        "status": "breeding_plan_created",
        "generation": next_generation,
        "population_per_variant": POPULATION_SIZE,
        "total_candidates": result["total_candidates"],
        "output": str(Path(args.output).resolve()),
    }, indent=2))


def build_parser():
    parser = argparse.ArgumentParser(description="NPE exam scoring, survivor selection and reproducible lineage planning")
    sub = parser.add_subparsers(dest="command", required=True)

    score = sub.add_parser("score", help="Score a balanced JSONL exam batch")
    score.add_argument("--input", required=True)
    score.add_argument("--output", required=True)
    score.add_argument("--expected-candidates", type=int)
    score.add_argument("--expected-questions", type=int)
    score.set_defaults(func=command_score)

    select = sub.add_parser("select", help="Select top candidates independently per variant")
    select.add_argument("--ranking", required=True)
    select.add_argument("--survivors", required=True, type=int)
    select.add_argument("--output", required=True)
    select.set_defaults(func=command_select)

    initial = sub.add_parser("plan-initial", help="Create the initial independent 192-adapter population plan")
    initial.add_argument("--output", required=True)
    initial.add_argument("--seed", required=True, type=int)
    initial.add_argument("--generation", type=int, default=1)
    initial.set_defaults(func=command_plan_initial)

    breed = sub.add_parser("plan-next", help="Create a reproducible 64-agent next-generation lineage plan")
    breed.add_argument("--ranking", required=True)
    breed.add_argument("--output", required=True)
    breed.add_argument("--seed", required=True, type=int)
    breed.add_argument("--next-generation", type=int)
    breed.set_defaults(func=command_plan_next)
    return parser


def main() -> int:
    args = build_parser().parse_args()
    if getattr(args, "survivors", 1) < 1:
        print("ERROR: survivors must be positive", file=sys.stderr)
        return 2
    try:
        args.func(args)
        return 0
    except (OSError, ValueError, json.JSONDecodeError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
