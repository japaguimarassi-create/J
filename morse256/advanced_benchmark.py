from __future__ import annotations

import json
import math
import random
from dataclasses import asdict, dataclass
from itertools import permutations
from pathlib import Path
from typing import Callable

QUESTION_COUNT = 5000
VARIANT_COUNT = 25
ROUND_COUNT = 250


@dataclass(frozen=True)
class Task:
    task_id: str
    question_id: int
    domain: str
    variant: int
    difficulty: str
    prompt: str
    answer: str


TOPICS = [
    ("Pure mathematics", "modular"), ("Number theory", "gcd"),
    ("Abstract algebra", "linear_system"), ("Calculus", "derivative"),
    ("Linear algebra", "matrix"), ("Combinatorics", "combinations"),
    ("Probability theory", "bayes"), ("Statistics", "statistics"),
    ("Geometry", "geometry"), ("Operations research", "assignment"),
    ("Classical mechanics", "kinematics"), ("Energy systems", "energy"),
    ("Thermodynamics", "thermo"), ("Electrical engineering", "circuits"),
    ("Fluid mechanics", "fluid"), ("Materials science", "materials"),
    ("Signal processing", "nyquist"), ("Control engineering", "control"),
    ("Quantum mechanics", "quantum"), ("Analytical chemistry", "stoichiometry"),
    ("Molecular biology", "genetics"), ("Epidemiology", "epidemiology"),
    ("Graph theory", "graph"), ("Dynamic programming", "knapsack"),
    ("String algorithms", "lcs"), ("Database engineering", "sql"),
    ("Python programming", "python_code"), ("C++ programming", "cpp_code"),
    ("Java programming", "java_code"), ("Software debugging", "debugging"),
    ("Computer networks", "subnet"), ("Operating systems", "scheduler"),
    ("Compiler construction", "parser"), ("Information theory", "entropy"),
    ("Formal logic", "logic"), ("Microeconomics", "elasticity"),
    ("Finance mathematics", "finance"), ("Project management", "critical_path"),
    ("Computer architecture", "cache"), ("Structural engineering", "materials"),
    ("Geophysics", "half_life"), ("Astronomy", "astronomy"),
    ("Music theory", "music"), ("Digital art", "art"),
    ("Distributed systems", "vector_clock"), ("Cryptography", "affine"),
    ("Machine learning", "ml_metrics"), ("Robotics", "robotics"),
    ("Historical method", "history"), ("Legal reasoning", "law"),
    ("Linguistics", "linguistics"), ("Literary analysis", "literature"),
    ("Ecology", "environment"), ("Agricultural science", "agriculture"),
    ("Psychometrics", "psychology"), ("Education research", "education"),
    ("Cybersecurity defense", "cyber_defense"), ("Communication systems", "communication"),
    ("Manufacturing", "manufacturing"), ("Geography", "geography"),
    ("Ethical reasoning", "ethics"), ("Biochemistry", "stoichiometry"),
    ("Data structures", "data_structures"), ("Transport systems", "graph"),
]


def _fraction(n: int, d: int) -> str:
    g = math.gcd(n, d)
    return f"{n // g}/{d // g}"


def _modular(r):
    a, e, m = r.randrange(10**5, 10**9), r.randrange(31, 1001), r.randrange(100_003, 900_001)
    return f"Determine the exact residue of {a}^{e} modulo {m}, without constructing the full power.", str(pow(a, e, m))


def _gcd(r):
    a, b = r.randrange(10**10, 10**15), r.randrange(10**10, 10**15)
    g = math.gcd(a, b)
    return f"Find gcd({a}, {b}) and lcm({a}, {b}) exactly.", f"gcd={g}; lcm={(a // g) * b}"


def _linear_system(r):
    while True:
        a, b, c, d = (r.randint(-50, 50) for _ in range(4))
        det = a * d - b * c
        if det:
            break
    x, y = r.randint(-1000, 1000), r.randint(-1000, 1000)
    u, v = a * x + b * y, c * x + d * y
    return f"Solve exactly over the integers: {a}x + ({b})y = {u}; {c}x + ({d})y = {v}.", f"x={x}; y={y}"


def _derivative(r):
    a, b, c, x = r.randint(-80, 80) or 1, r.randint(-500, 500), r.randint(-500, 500), r.randint(-30, 30)
    value = 3 * a * x * x + 2 * b * x + c
    return f"For f(x)={a}x^3+({b})x^2+({c})x+17, compute f'({x}) exactly.", str(value)


def _matrix(r):
    a = [[r.randint(-30, 30) for _ in range(3)] for _ in range(3)]
    b = [[r.randint(-30, 30) for _ in range(3)] for _ in range(3)]
    out = [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    return f"Multiply these 3x3 matrices exactly: A={a}; B={b}. Return the product as nested rows.", json.dumps(out, separators=(",", ":"))


def _combinations(r):
    n, k = r.randint(45, 120), r.randint(8, 18)
    return f"Compute C({n},{k}) exactly and explain no rounding is allowed.", str(math.comb(n, k))


def _statistics(r):
    values = [r.randint(-10000, 10000) for _ in range(21)]
    ordered = sorted(values)
    mean = sum(values) / len(values)
    variance = sum((x - mean) ** 2 for x in values) / len(values)
    answer = f"median={ordered[len(ordered)//2]}; mean={mean:.6f}; population_variance={variance:.6f}"
    return f"For the full data set {values}, calculate the median, arithmetic mean, and population variance.", answer


def _bayes(r):
    population = r.randint(20_000, 200_000)
    prevalence = r.randint(10, 500)
    sensitivity = r.randint(8500, 9950)
    specificity = r.randint(8500, 9950)
    diseased = population * prevalence // 10_000
    healthy = population - diseased
    true_pos = diseased * sensitivity // 10_000
    false_pos = healthy * (10_000 - specificity) // 10_000
    prompt = (f"A population has {population} people. Prevalence={prevalence/100:.2f}%, "
              f"sensitivity={sensitivity/100:.2f}%, specificity={specificity/100:.2f}%. "
              "Using the integer counts implied by floor at each stage, compute PPV as a simplified fraction.")
    return prompt, _fraction(true_pos, true_pos + false_pos)


def _geometry(r):
    x, y, z = (r.randint(7, 500) for _ in range(3))
    return f"A rectangular solid has side lengths {x}, {y}, and {z}. Find its exact volume and total surface area.", f"volume={x*y*z}; surface_area={2*(x*y+y*z+x*z)}"


def _kinematics(r):
    v, a, t = r.randint(-100, 100), 2 * r.randint(-50, 50), r.randint(3, 100)
    displacement = v * t + a * t * t // 2
    final_velocity = v + a * t
    return f"A body has initial velocity {v} m/s and constant acceleration {a} m/s^2 for {t} s. Find displacement and final velocity.", f"displacement={displacement}; final_velocity={final_velocity}"


def _energy(r):
    mass, height, speed = r.randint(2, 1000), r.randint(2, 500), r.randint(2, 200)
    potential, kinetic = mass * 10 * height, mass * speed * speed / 2
    return f"Using g=10 m/s^2, calculate gravitational potential energy and kinetic energy for m={mass} kg, h={height} m, v={speed} m/s.", f"potential={potential}; kinetic={kinetic:.1f}"


def _circuits(r):
    a, b = r.randint(2, 500), r.randint(2, 500)
    return f"Two ideal resistors of {a} ohms and {b} ohms are connected in parallel. Give the equivalent resistance as a simplified fraction in ohms.", _fraction(a*b, a+b)


def _thermo(r):
    p1, v1, t1, v2 = r.randint(100, 900), r.randint(2, 20), r.randint(200, 500), r.randint(2, 20)
    t2 = t1 * v2 * r.randint(1, 5) // v1
    numerator, denominator = p1 * v1 * t2, t1 * v2
    return f"An ideal gas changes state at constant amount: P1={p1} kPa, V1={v1} L, T1={t1} K, V2={v2} L, T2={t2} K. Use the combined gas law to find P2 as a simplified fraction.", _fraction(numerator, denominator)


def _stoichiometry(r):
    a, b = r.randint(10, 1000), r.randint(10, 1000)
    product = min(a, b // 2)
    return f"For the balanced reaction A + 2B -> C, there are {a} mol of A and {b} mol of B. Determine the limiting reagent and maximum mol of C.", f"limiting={'A' if a <= b//2 else 'B'}; product={product}"


def _genetics(r):
    children, successes = r.randint(8, 30), r.randint(0, 8)
    while successes > children:
        successes = r.randint(0, children)
    return f"Two heterozygous parents have offspring independently; probability of the recessive phenotype is 1/4. Find the exact probability of exactly {successes} recessive offspring among {children}.", _fraction(math.comb(children, successes) * 3**(children-successes), 4**children)


def _epidemiology(r):
    cases, population = r.randint(100, 5000), r.randint(50_000, 500_000)
    return f"A surveillance system records {cases} new cases in a population of {population}. Compute incidence per 100,000 people, rounded to 3 decimals.", f"{cases/population*100000:.3f}"


def _graph(r):
    n = 8
    edges = []
    for i in range(n - 1):
        edges.append((i, i + 1, r.randint(1, 40)))
    for i in range(n):
        for j in range(i + 2, n):
            if r.random() < 0.35:
                edges.append((i, j, r.randint(1, 60)))
    dist = [10**9] * n
    paths = [None] * n
    dist[0], paths[0] = 0, [0]
    for i in range(n):
        for u, v, w in edges:
            if u == i and dist[u] + w < dist[v]:
                dist[v], paths[v] = dist[u] + w, paths[u] + [v]
    return f"Find the shortest path from 0 to 7 in this directed weighted acyclic graph. Edges (u,v,w): {edges}. Return distance and path.", f"distance={dist[7]}; path={'->'.join(map(str, paths[7]))}"


def _knapsack(r):
    items = [(r.randint(2, 30), r.randint(5, 80)) for _ in range(12)]
    capacity = r.randint(45, 100)
    best_value, best_weight, best_mask = -1, 0, 0
    for mask in range(1 << len(items)):
        weight = sum(items[i][0] for i in range(len(items)) if mask >> i & 1)
        value = sum(items[i][1] for i in range(len(items)) if mask >> i & 1)
        if weight <= capacity and (value > best_value or (value == best_value and weight < best_weight)):
            best_value, best_weight, best_mask = value, weight, mask
    chosen = [i for i in range(len(items)) if best_mask >> i & 1]
    return f"Solve the exact 0/1 knapsack problem. Capacity={capacity}; items as (weight,value): {items}. Return maximum value, selected total weight, and zero-based selected indices.", f"value={best_value}; weight={best_weight}; indices={chosen}"


def _lcs(r):
    alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    a = "".join(r.choice(alphabet) for _ in range(24))
    b = "".join(r.choice(alphabet) for _ in range(24))
    dp = [[0] * (len(b)+1) for _ in range(len(a)+1)]
    for i in range(1, len(a)+1):
        for j in range(1, len(b)+1):
            dp[i][j] = dp[i-1][j-1] + 1 if a[i-1] == b[j-1] else max(dp[i-1][j], dp[i][j-1])
    return f"Find the length of the longest common subsequence (not substring) of A={a} and B={b}.", str(dp[-1][-1])


def _sql(r):
    table = r.choice(["transactions", "employees", "measurements", "shipments", "experiments"])
    col = r.choice(["amount", "score", "salary", "duration", "quantity"])
    threshold, group = r.randint(100, 9000), r.choice(["region", "department", "category", "project_id"])
    limit = r.randint(2, 20)
    query = f"SELECT {group}, COUNT(*) AS total, AVG({col}) AS mean_value FROM {table} WHERE {col} >= {threshold} GROUP BY {group} HAVING COUNT(*) >= {limit} ORDER BY mean_value DESC, {group} ASC;"
    return f"Write one standards-compliant SQL query for this exact requirement: table={table}; retain rows where {col}>={threshold}; group by {group}; return group, count, and average; retain groups with at least {limit} rows; sort average descending then group ascending.", query


CODE_TEMPLATES = [
    ("python", "Implement solve(values) to return the maximum sum of a non-empty contiguous subarray in O(n).", "def solve(values):\n    if not values:\n        raise ValueError('values must not be empty')\n    current = best = values[0]\n    for value in values[1:]:\n        current = max(value, current + value)\n        best = max(best, current)\n    return best"),
    ("python", "Implement solve(values, target) to return the first index where target could be inserted in sorted values, in O(log n).", "def solve(values, target):\n    lo, hi = 0, len(values)\n    while lo < hi:\n        mid = (lo + hi) // 2\n        if values[mid] < target:\n            lo = mid + 1\n        else:\n            hi = mid\n    return lo"),
    ("python", "Implement solve(values) to count inversions (i<j and values[i]>values[j]) in O(n log n).", "def solve(values):\n    def sort_count(items):\n        if len(items) <= 1:\n            return items, 0\n        mid = len(items) // 2\n        left, a = sort_count(items[:mid])\n        right, b = sort_count(items[mid:])\n        merged, i, j, count = [], 0, 0, a + b\n        while i < len(left) and j < len(right):\n            if left[i] <= right[j]:\n                merged.append(left[i]); i += 1\n            else:\n                merged.append(right[j]); j += 1\n                count += len(left) - i\n        merged.extend(left[i:]); merged.extend(right[j:])\n        return merged, count\n    return sort_count(list(values))[1]"),
    ("cpp17", "Implement long long solve(long long a, long long b) using the iterative Euclidean algorithm; handle negative inputs.", "long long solve(long long a, long long b) {\n    a = a < 0 ? -a : a;\n    b = b < 0 ? -b : b;\n    while (b != 0) {\n        long long r = a % b;\n        a = b;\n        b = r;\n    }\n    return a;\n}"),
    ("cpp17", "Implement int solve(const vector<int>& a, int target) returning the lower_bound index in O(log n).", "int solve(const vector<int>& a, int target) {\n    int lo = 0, hi = static_cast<int>(a.size());\n    while (lo < hi) {\n        int mid = lo + (hi - lo) / 2;\n        if (a[mid] < target) lo = mid + 1;\n        else hi = mid;\n    }\n    return lo;\n}"),
    ("java21", "Implement static int solve(int[] values, int target) returning the lower_bound index in O(log n).", "static int solve(int[] values, int target) {\n    int lo = 0, hi = values.length;\n    while (lo < hi) {\n        int mid = lo + (hi - lo) / 2;\n        if (values[mid] < target) lo = mid + 1;\n        else hi = mid;\n    }\n    return lo;\n}"),
    ("java21", "Implement static long solve(long[] values) returning the maximum sum of a non-empty contiguous subarray; reject an empty array.", "static long solve(long[] values) {\n    if (values.length == 0) throw new IllegalArgumentException(\"empty array\");\n    long current = values[0], best = values[0];\n    for (int i = 1; i < values.length; i++) {\n        current = Math.max(values[i], current + values[i]);\n        best = Math.max(best, current);\n    }\n    return best;\n}"),
]


def _code(r, language=None):
    choices = [item for item in CODE_TEMPLATES if language is None or item[0] == language]
    lang, prompt, code = r.choice(choices)
    max_n = r.randint(100_000, 2_000_000)
    value_bound = r.randint(100_000, 1_000_000_000)
    profile = r.choice([
        "duplicate values are common and negative values are valid",
        "the input may be empty where the function contract permits it",
        "the input may be strictly increasing, decreasing, or contain long equal runs",
        "stress tests include repeated extremes and values close to both bounds",
        "the implementation must preserve correctness on the largest permitted input",
    ])
    constraints = f"Constraint profile: n <= {max_n}; integer magnitude <= {value_bound}; {profile}."
    return f"Language: {lang}. {prompt} {constraints} Return complete code only.", code


def _debugging(r):
    cases = [
        ("def solve(a):\n    return a.sort()", "Return a new sorted list without mutating the input.", "def solve(a):\n    return sorted(a)", [r.randint(-500,500) for _ in range(9)]),
        ("def solve(n):\n    total = 0\n    for i in range(n):\n        total += i\n    return total", "Return the sum of all integers from 1 through n, inclusive.", "def solve(n):\n    return n * (n + 1) // 2", r.randint(100,100000)),
        ("def solve(values):\n    return values[len(values)]", "Return the last item and raise ValueError for empty input.", "def solve(values):\n    if not values:\n        raise ValueError('empty input')\n    return values[-1]", [r.randint(-10**6,10**6) for _ in range(7)]),
    ]
    broken, contract, fixed, sample = r.choice(cases)
    return f"Debug this Python function and satisfy its exact contract: {contract}\nBuggy code:\n{broken}\nStress-test input: {sample}. Return corrected code only.", fixed


def _subnet(r):
    octets = [192, 168, r.randint(0, 250), r.randint(1, 254)]
    prefix = r.randint(17, 30)
    ip = sum(part << (24 - 8*i) for i, part in enumerate(octets))
    mask = (0xffffffff << (32-prefix)) & 0xffffffff
    network, broadcast = ip & mask, (ip & mask) | (0xffffffff ^ mask)
    def fmt(value):
        return ".".join(str((value >> shift) & 255) for shift in (24, 16, 8, 0))
    return f"For IPv4 address {'.'.join(map(str,octets))}/{prefix}, calculate the network address, broadcast address, and total address count.", f"network={fmt(network)}; broadcast={fmt(broadcast)}; addresses={2**(32-prefix)}"


def _scheduler(r):
    processes = [(f"P{i}", r.randint(0, 20), r.randint(1, 30)) for i in range(7)]
    time_now, remaining, order, waiting = 0, list(processes), [], {}
    while remaining:
        ready = [p for p in remaining if p[1] <= time_now]
        if not ready:
            time_now = min(p[1] for p in remaining)
            ready = [p for p in remaining if p[1] <= time_now]
        p = min(ready, key=lambda x: (x[2], x[1], x[0]))
        name, arrival, burst = p
        waiting[name] = time_now - arrival
        time_now += burst
        order.append(name)
        remaining.remove(p)
    avg = sum(waiting.values()) / len(waiting)
    return f"Apply non-preemptive shortest-job-first CPU scheduling. Processes (name, arrival, burst): {processes}. Return execution order and mean waiting time.", f"order={','.join(order)}; average_wait={avg:.4f}"


def _parser(r):
    seq = "".join(r.choice("()") for _ in range(80))
    depth = maximum = 0
    valid = True
    for ch in seq:
        depth += 1 if ch == "(" else -1
        maximum = max(maximum, depth)
        if depth < 0:
            valid = False
    valid = valid and depth == 0
    return f"Analyze this parenthesis stream. Report whether it is balanced and its maximum nesting depth: {seq}", f"balanced={str(valid).lower()}; max_depth={maximum}"


def _entropy(r):
    a, b = r.randint(1, 10000), r.randint(1, 10000)
    total = a + b
    h = -(a/total)*math.log2(a/total) - (b/total)*math.log2(b/total)
    return f"A binary source emits symbols with counts A={a}, B={b} in a large sample. Estimate empirical Shannon entropy in bits/symbol to 8 decimal places.", f"{h:.8f}"


def _logic(r):
    a, b, c, d, e, f, g, h = (r.choice([True, False]) for _ in range(8))
    value = ((a and not b) or (c ^ d)) and ((e or f) == (g and not h))
    prompt = (f"Evaluate ((A AND NOT B) OR (C XOR D)) AND ((E OR F) IFF (G AND NOT H)) "
              f"for A={a}, B={b}, C={c}, D={d}, E={e}, F={f}, G={g}, H={h}. Return true or false.")
    return prompt, str(value).lower()


def _elasticity(r):
    p1, p2, q1, q2 = r.randint(10, 100), r.randint(101, 250), r.randint(100, 1000), r.randint(50, 1500)
    ep = (q2-q1) / ((q1+q2)/2)
    pp = (p2-p1) / ((p1+p2)/2)
    return f"Using the midpoint method, calculate price elasticity of demand between P1={p1}, P2={p2}, Q1={q1}, Q2={q2}. Return the signed value to 6 decimals.", f"{ep/pp:.6f}"


def _finance(r):
    principal, basis_points, years = r.randint(5000, 5_000_000), r.randint(100, 1800), r.randint(3, 30)
    amount = principal * (1 + basis_points/10000) ** years
    return f"Compute the final balance of principal {principal} with annual compound interest {basis_points/100:.2f}% for {years} full years, no deposits or withdrawals. Round to 2 decimals.", f"{amount:.2f}"


def _critical_path(r):
    n = 8
    duration = [r.randint(1, 20) for _ in range(n)]
    pred = {i: ([i-1] if i else []) for i in range(n)}
    for i in range(n):
        for j in range(i+2, n):
            if r.random() < 0.2:
                pred[j].append(i)
    finish, path = {}, {}
    for i in range(n):
        parent = max(pred[i], key=lambda p: finish[p], default=None)
        finish[i] = duration[i] + (finish[parent] if parent is not None else 0)
        path[i] = (path[parent] + [i]) if parent is not None else [i]
    end = max(range(n), key=lambda i: finish[i])
    return f"Find the critical path and project duration. Task durations: {duration}. Prerequisites by task index: {pred}.", f"duration={finish[end]}; path={'->'.join(map(str,path[end]))}"


def _cache(r):
    hit, miss_rate, penalty = r.randint(1, 10), r.randint(1, 30)/100, r.randint(30, 500)
    return f"A memory hierarchy has hit time {hit} ns, miss rate {miss_rate:.2f}, and miss penalty {penalty} ns. Calculate average memory access time using AMAT=hit_time+miss_rate*miss_penalty, to 4 decimals.", f"{hit+miss_rate*penalty:.4f}"


def _nyquist(r):
    max_frequency = r.randint(1000, 10_000_000)
    return f"A band-limited signal has maximum frequency {max_frequency} Hz. Give the minimum theoretical Nyquist sampling frequency in Hz and a practical rate with 20% margin.", f"nyquist={2*max_frequency}; practical={math.ceil(2.4*max_frequency)}"


def _materials(r):
    force, area, length, extension = r.randint(1000, 100000), r.randint(2, 200), r.randint(100, 2000), r.randint(1, 50)
    stress = force / area
    strain = extension / length
    modulus = stress / strain
    return f"A specimen has force={force} N, cross-sectional area={area} mm^2, original length={length} mm, extension={extension} mm. Calculate stress (MPa), strain, and Young modulus (MPa), each to 6 decimals.", f"stress={stress:.6f}; strain={strain:.6f}; young_modulus={modulus:.6f}"


def _fluid(r):
    density, height, pressure = r.randint(700, 1400), r.randint(1, 100), r.randint(90_000, 120_000)
    result = pressure + density * 9.81 * height
    return f"At depth h={height} m in a static fluid with density {density} kg/m^3 and surface pressure {pressure} Pa, calculate absolute pressure using g=9.81 m/s^2.", f"{result:.2f}"


def _half_life(r):
    initial, half_life, elapsed = 1000 * r.randint(1, 1000), r.randint(1, 100), r.randint(1, 8)
    remaining = initial / (2 ** elapsed)
    return f"A radioactive sample starts at {initial} nuclei. Its half-life is {half_life} years. How many nuclei remain after {elapsed*half_life} years under the ideal discrete half-life model?", f"{int(remaining)}"


def _music(r):
    note = r.randint(0, 11)
    shift = r.randint(-48, 48)
    names = ["C","C#","D","D#","E","F","F#","G","G#","A","A#","B"]
    return f"Transpose pitch class {names[note]} by {shift} semitones. Return the resulting pitch class using sharp notation.", names[(note+shift)%12]


def _art(r):
    hue, shift = r.randint(0, 359), r.randint(-720, 720)
    return f"An HSL color has hue {hue} degrees. Rotate the hue by {shift} degrees and normalize to [0,360). Return only the resulting hue.", str((hue+shift)%360)


def _vector_clock(r):
    a = [r.randint(1, 8) for _ in range(3)]
    mode = r.choice(["before", "after", "concurrent"])
    if mode == "before":
        b = [a[i] + r.randint(0, 5) for i in range(3)]
        if b == a: b[0] += 1
    elif mode == "after":
        b = [max(0, a[i] - r.randint(0, 5)) for i in range(3)]
        if b == a: b[0] += 1
    else:
        b = [a[0] + r.randint(1, 5), max(0, a[1] - r.randint(1, 5)), a[2] + r.randint(0, 2)]
    le = all(x <= y for x, y in zip(a,b))
    ge = all(x >= y for x, y in zip(a,b))
    result = "before" if le and a != b else "after" if ge and a != b else "equal" if a == b else "concurrent"
    return f"Compare vector clocks A={a} and B={b}. State whether A happened-before B, B happened-before A, they are equal, or concurrent.", result


def _affine(r):
    a = r.choice([1,3,5,7,9,11,15,17,19,21,23,25])
    b = r.randrange(26)
    text = "".join(r.choice("ABCDEFGHIJKLMNOPQRSTUVWXYZ") for _ in range(18))
    cipher = "".join(chr((a*(ord(ch)-65)+b)%26+65) for ch in text)
    inv = pow(a, -1, 26)
    decoded = "".join(chr((inv*((ord(ch)-65)-b))%26+65) for ch in cipher)
    return f"Decrypt affine ciphertext {cipher} over A=0,...,Z=25 using E(x)=({a}x+{b}) mod 26. Return uppercase plaintext.", decoded


def _assignment(r):
    costs = [[r.randint(1, 99) for _ in range(4)] for _ in range(4)]
    best = min((sum(costs[i][p[i]] for i in range(4)), p) for p in permutations(range(4)))
    return f"Find the minimum-cost one-to-one assignment for this 4x4 cost matrix (row i assigned to column p[i]): {costs}. Return total cost and assignment.", f"cost={best[0]}; assignment={list(best[1])}"


def _ml_metrics(r):
    tp, fp, fn, tn = (r.randint(20, 5000) for _ in range(4))
    precision, recall = tp/(tp+fp), tp/(tp+fn)
    f1 = 2*precision*recall/(precision+recall)
    return f"From confusion counts TP={tp}, FP={fp}, FN={fn}, TN={tn}, calculate precision, recall, and F1 to 6 decimals.", f"precision={precision:.6f}; recall={recall:.6f}; f1={f1:.6f}"


def _robotics(r):
    x, y, dx, dy = r.randint(-1000,1000), r.randint(-1000,1000), r.randint(-500,500), r.randint(-500,500)
    angle = r.choice([0,90,180,270])
    pairs = {0:(x,y),90:(-y,x),180:(-x,-y),270:(y,-x)}
    rx, ry = pairs[angle]
    return f"Rotate point ({x},{y}) counterclockwise by {angle} degrees, then translate by ({dx},{dy}). Give final integer coordinates.", f"({rx+dx},{ry+dy})"


def _history(r):
    labels = ["Archive A", "Archive B", "Archive C", "Archive D", "Archive E"]
    years = r.sample(range(1600, 2025), 5)
    records = list(zip(labels, years))
    r.shuffle(records)
    earliest = min(records, key=lambda x: x[1])[0]
    return f"Historical-method exercise using fictional primary-source records only. Dates: {records}. Which archive is earliest? Do not use outside historical knowledge.", earliest


def _law(r):
    threshold = r.randint(18, 90)
    age, signed, exception = r.randint(15, 95), r.choice([True,False]), r.choice([True,False])
    allowed = (age >= threshold and signed) or exception
    prompt = (f"Apply this fictional rule only: approval is valid when age >= {threshold} AND consent is signed; "
              f"an explicit statutory exception overrides both conditions. Case: age={age}, "
              f"signed_consent={str(signed).lower()}, exception={str(exception).lower()}. Is approval valid?")
    return prompt, str(allowed).lower()


def _linguistics(r):
    stem = r.choice(["tal","mep","sor","vint","dak","lum","brak","nuv","zel","qor","fim","drav","kesh","torv","plim","garn","vesk","morl","thav","jex"])
    suffix = r.choice(["a","e","i","o","u"])
    plural = r.choice(["-s","-en","-im"])
    word = stem + suffix
    result = word + ({"-s":"s","-en":"en","-im":"im"}[plural])
    return f"In a constructed language, singular nouns ending in a vowel form the plural by appending {plural}. Give the plural of {word}.", result


def _literature(r):
    agent = r.choice(["the archivist","the investigator","the courier","the curator","the analyst","the translator","the conservator","the surveyor"])
    recipient = r.choice(["the council","the historian","the laboratory","the publisher","the tribunal","the museum","the observatory","the research team"])
    document = r.choice(["the sealed manuscript","the evidence packet","the recovered map","the coded journal","the original recording","the encrypted ledger","the damaged photograph","the field notebook"])
    events = [
        f"{agent} discovers {document}",
        f"{agent} verifies the origin of {document}",
        f"{agent} seals {document}",
        f"the courier transfers {document}",
        f"{recipient} receives and logs {document}",
    ]
    constraints = [
        "discovery precedes origin verification",
        "verification must precede sealing",
        "transfer occurs only after sealing",
        "receipt and logging happen only after transfer",
    ]
    order = events[:]
    r.shuffle(order)
    prompt = f"In this fictional evidence chain, the events are {order}. Constraints: {'; '.join(constraints)}. Give one valid chronological order."
    return prompt, " -> ".join(events)


def _environment(r):
    initial, reductions, additions = r.randint(10000,1000000), r.randint(1000,8000), r.randint(1000,8000)
    result = initial - initial*reductions//10000 + initial*additions//10000
    return f"A system emits {initial} kg CO2e. A project cuts emissions by {reductions/100:.2f}% of baseline and another source adds {additions/100:.2f}% of baseline. Compute the net annual emissions in kg CO2e using integer floor for each adjustment.", str(result)


def _agriculture(r):
    area, rate = r.randint(1,500), r.randint(20,300)
    total = area * rate
    return f"A field of {area} hectares requires fertilizer at {rate} kg/ha. Calculate total fertilizer in kg and tonnes.", f"kg={total}; tonnes={total/1000:.3f}"


def _psychology(r):
    m1, m2, s1, s2, n1, n2 = r.randint(10,100), r.randint(10,100), r.randint(5,30), r.randint(5,30), r.randint(20,200), r.randint(20,200)
    pooled = math.sqrt(((n1-1)*s1*s1+(n2-1)*s2*s2)/(n1+n2-2))
    d = (m1-m2)/pooled
    return f"Compute Cohen's d for independent groups: mean1={m1}, SD1={s1}, n1={n1}; mean2={m2}, SD2={s2}, n2={n2}, using pooled sample standard deviation. Round to 6 decimals.", f"{d:.6f}"


def _education(r):
    scores = [r.randint(0,100) for _ in range(8)]
    weights = [10,10,10,10,15,15,15,15]
    result = sum(a*b for a,b in zip(scores,weights))/100
    return f"An assessment uses scores {scores} with weights {weights} percent in matching order. Compute the final weighted score to 4 decimals.", f"{result:.4f}"


def _cyber_defense(r):
    severity, exposure, exploitability, control = (r.randint(1,10) for _ in range(4))
    risk = severity * exposure * exploitability * (11-control)
    return f"Defensive risk-prioritization exercise. Given severity={severity}, exposure={exposure}, exploitability={exploitability}, and control_strength={control} (all 1-10), compute score severity*exposure*exploitability*(11-control).", str(risk)


def _communication(r):
    bandwidth, snr = r.randint(1000,1000000), r.randint(1,10000)/100
    capacity = bandwidth * math.log2(1+snr)
    return f"Use Shannon capacity C=B*log2(1+S/N), with B={bandwidth} Hz and linear S/N={snr:.2f}. Return capacity in bit/s to 3 decimals.", f"{capacity:.3f}"


def _manufacturing(r):
    units, hours, yield_bp = r.randint(1000,100000), r.randint(2,24), r.randint(8500,9999)
    good = units * yield_bp // 10000
    return f"A line starts {units} units over {hours} hours with first-pass yield {yield_bp/100:.2f}%. Using floor for good units, calculate good units and good units/hour to 3 decimals.", f"good_units={good}; rate={good/hours:.3f}"


def _geography(r):
    rows, cols = r.randint(10,100), r.randint(10,100)
    x1, y1, x2, y2 = (r.randint(0, rows-1), r.randint(0, cols-1), r.randint(0, rows-1), r.randint(0, cols-1))
    distance = abs(x1-x2)+abs(y1-y2)
    ways = math.comb(distance, abs(x1-x2))
    return f"On an unobstructed rectangular grid with four-direction movement, find the Manhattan distance and number of shortest paths from ({x1},{y1}) to ({x2},{y2}).", f"distance={distance}; paths={ways}"


def _ethics(r):
    priority = r.randint(1,5)
    options = [(f"Option {i}", r.randint(1,5), r.randint(1,5)) for i in range(4)]
    chosen = min(options, key=lambda x:(-(x[1]*priority+x[2]*(6-priority)), x[0]))
    return f"Formal decision exercise, not a claim about real-world morality. Rule: maximize score benefit*{priority}+harm_reduction*{6-priority}. Options (name,benefit,harm_reduction): {options}. Choose the highest scoring option; break ties lexicographically by name.", chosen[0]


def _data_structures(r):
    values = [r.randint(-10000,10000) for _ in range(15)]
    target = r.choice(values)
    seen, pair = {}, None
    for i, value in enumerate(values):
        if target-value in seen:
            pair = (seen[target-value], i)
            break
        if value not in seen:
            seen[value] = i
    return f"Scan array {values} from left to right. Find the first pair of distinct indices whose values sum to {target}, using the earliest second index. Return indices or none.", str(pair)


def _astronomy(r):
    distance, angle_milliarcsec = r.randint(1,10000), r.randint(1,5000)
    # Small-angle approximation: diameter in AU for distance in parsecs and angle in arcseconds.
    diameter = distance * angle_milliarcsec / 1000
    return f"Using the small-angle relation diameter(AU)=distance(pc)*angular_diameter(arcsec), calculate diameter for distance={distance} pc and angle={angle_milliarcsec} milliarcseconds. Return AU to 3 decimals.", f"{diameter:.3f}"


def _energy_control(r):
    resistance, capacitance = r.randint(100,100000), r.randint(1,10000)
    tau_seconds = resistance * capacitance * 1e-9
    return f"A first-order RC circuit has R={resistance} ohms and C={capacitance} nF. Calculate time constant RC in seconds.", f"{tau_seconds:.9f}"


def _quantum(r):
    a, b = r.randint(1, 1000), r.randint(1, 1000)
    total = a*a + b*b
    return f"A normalized two-state quantum system has real amplitudes proportional to {a} for state |0> and {b} for state |1>. Give both measurement probabilities as simplified fractions.", f"P(0)={_fraction(a*a,total)}; P(1)={_fraction(b*b,total)}"


GENERATORS: dict[str, Callable] = {
    "modular": _modular, "gcd": _gcd, "linear_system": _linear_system,
    "derivative": _derivative, "matrix": _matrix, "combinations": _combinations,
    "statistics": _statistics, "bayes": _bayes, "geometry": _geometry,
    "kinematics": _kinematics, "energy": _energy, "circuits": _circuits,
    "thermo": _thermo, "stoichiometry": _stoichiometry, "genetics": _genetics,
    "epidemiology": _epidemiology, "graph": _graph, "knapsack": _knapsack,
    "lcs": _lcs, "sql": _sql, "python_code": lambda r: _code(r, "python"),
    "cpp_code": lambda r: _code(r, "cpp17"), "java_code": lambda r: _code(r, "java21"),
    "debugging": _debugging, "subnet": _subnet, "scheduler": _scheduler,
    "parser": _parser, "entropy": _entropy, "logic": _logic,
    "elasticity": _elasticity, "finance": _finance, "critical_path": _critical_path,
    "cache": _cache, "nyquist": _nyquist, "materials": _materials,
    "fluid": _fluid, "half_life": _half_life, "music": _music, "art": _art,
    "vector_clock": _vector_clock, "affine": _affine, "assignment": _assignment,
    "ml_metrics": _ml_metrics, "robotics": _robotics, "history": _history,
    "law": _law, "linguistics": _linguistics, "literature": _literature,
    "environment": _environment, "agriculture": _agriculture,
    "psychology": _psychology, "education": _education,
    "cyber_defense": _cyber_defense, "communication": _communication,
    "manufacturing": _manufacturing, "geography": _geography,
    "ethics": _ethics, "data_structures": _data_structures,
    "astronomy": _astronomy, "control": _energy_control, "quantum": _quantum,
}


def _mixed_seed(seed: int, question_id: int, variant: int = 0) -> int:
    value = (seed & 0xFFFFFFFF) ^ ((question_id + 1) * 0x9E3779B1) ^ ((variant + 1) * 0x85EBCA77)
    value ^= value >> 16
    value = (value * 0x7FEB352D) & 0xFFFFFFFF
    value ^= value >> 15
    return value


def _domain_schedule(seed: int, count: int) -> list[tuple[str, str]]:
    rng = random.Random(seed ^ 0x2565000)
    schedule = (TOPICS * ((count + len(TOPICS)-1)//len(TOPICS)))[:count]
    rng.shuffle(schedule)
    return schedule


def selected_variant(seed: int, question_id: int, epoch: int) -> int:
    order = list(range(VARIANT_COUNT))
    random.Random(_mixed_seed(seed, question_id)).shuffle(order)
    return order[epoch % VARIANT_COUNT]


def make_task(seed: int, question_id: int, variant: int, domain: tuple[str, str]) -> Task:
    domain_name, generator_name = domain
    rng = random.Random(_mixed_seed(seed, question_id, variant))
    prompt, answer = GENERATORS[generator_name](rng)
    framed = (
        f"EXTRA-HARD MULTIDISCIPLINARY EVALUATION. Domain: {domain_name}. "
        "Solve the exact task, obey all constraints, verify edge cases, and return the requested format only. "
        + prompt
    )
    return Task(
        task_id=f"Q{question_id:05d}-V{variant+1:02d}",
        question_id=question_id,
        domain=domain_name,
        variant=variant + 1,
        difficulty="extra-hard",
        prompt=framed,
        answer=str(answer),
    )


def build_epoch_tasks(seed: int = 256, epoch: int = 0, question_count: int = QUESTION_COUNT) -> list[Task]:
    if not 0 <= epoch < ROUND_COUNT:
        raise ValueError(f"round must be in [0, {ROUND_COUNT-1}]")
    if question_count < 1:
        raise ValueError("question_count must be positive")
    schedule = _domain_schedule(seed, question_count)
    tasks = [
        make_task(seed, qid, selected_variant(seed, qid, epoch), schedule[qid])
        for qid in range(question_count)
    ]
    random.Random(_mixed_seed(seed, epoch, 0x5A17)).shuffle(tasks)
    return tasks


def build_question_variants(seed: int, question_id: int, domain: tuple[str, str]) -> list[Task]:
    return [make_task(seed, question_id, variant, domain) for variant in range(VARIANT_COUNT)]


def write_epoch(path: str = "data/advanced_epoch.jsonl", seed: int = 256, epoch: int = 0) -> int:
    target = Path(path)
    target.parent.mkdir(parents=True, exist_ok=True)
    tasks = build_epoch_tasks(seed, epoch)
    with target.open("w", encoding="utf-8") as handle:
        for task in tasks:
            handle.write(json.dumps(asdict(task), ensure_ascii=False) + "\n")
    return len(tasks)


if __name__ == "__main__":
    print(json.dumps({
        "questions_per_epoch": len(build_epoch_tasks()),
        "variants_per_question": VARIANT_COUNT,
        "total_variant_presentations": QUESTION_COUNT * VARIANT_COUNT,
        "domains": len(TOPICS),
        "domain_families": len(GENERATORS),
    }))
