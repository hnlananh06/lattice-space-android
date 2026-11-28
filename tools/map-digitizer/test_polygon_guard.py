"""Behavioral regression tests for the actual generator's baseline guard.

Execute only its pure comparison definitions and real guard statement, avoiding
module-level dataset generation/writes. Expected manifests are read-only inputs.
"""
import ast
import copy
import json
from pathlib import Path
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]
SCRIPT = Path(__file__).with_name('build_map.py')
BASELINE = ROOT / 'docs/architecture/map-design/id-manifest-snapshot.json'


def run_actual_guard(expected, candidate):
    tree = ast.parse(SCRIPT.read_text(), filename=str(SCRIPT))
    namespace = {'json': json}
    # Loading these real definitions has no generator side effects. Before the
    # fix none exist; the same original guard still executes and fails RED.
    functions = [node for node in tree.body if isinstance(node, ast.FunctionDef)
                 and node.name in {'canonical_ring', 'manifest_comparison_value',
                                   'manifests_equal'}]
    guard = next(node for node in tree.body if isinstance(node, ast.If)
                 and ast.unparse(node.test) == 'manifest_path.exists()')
    exec(compile(ast.Module(body=functions, type_ignores=[]), str(SCRIPT), 'exec'), namespace)
    with tempfile.TemporaryDirectory(prefix='lattice-guard-test-') as directory:
        path = Path(directory) / 'manifest.json'
        path.write_text(json.dumps(expected))
        original_bytes = path.read_bytes()
        namespace.update(manifest_path=path, manifest=candidate)
        try:
            exec(compile(ast.Module(body=[guard], type_ignores=[]), str(SCRIPT), 'exec'), namespace)
        except AssertionError:
            accepted = False
        else:
            accepted = True
        assert path.read_bytes() == original_bytes, 'comparison must not write its input'
    return accepted


def rotate_closed(ring, offset):
    vertices = ring[:-1]
    vertices = vertices[offset:] + vertices[:offset]
    return vertices + [vertices[0]]


class PolygonGuardTests(unittest.TestCase):
    def setUp(self):
        self.expected = json.loads(BASELINE.read_bytes())
        self.candidate = copy.deepcopy(self.expected)

    def check_rejected(self):
        self.assertFalse(run_actual_guard(self.expected, self.candidate))

    def test_identical_manifest_accepted(self):
        self.assertTrue(run_actual_guard(self.expected, self.candidate))

    def test_zrg_0002_generated_start_regression(self):
        ring = self.candidate['regions']['zrg_0002'][1]['coordinates'][0]
        self.assertEqual(ring[0], [63.0, 0.0])
        self.assertEqual(ring[5], [30.45, 49.65])
        self.candidate['regions']['zrg_0002'][1]['coordinates'][0] = rotate_closed(ring, 5)
        before = copy.deepcopy(self.candidate)
        self.assertTrue(run_actual_guard(self.expected, self.candidate))
        self.assertEqual(self.candidate, before, 'guard must not mutate candidate')

    def test_every_outer_cyclic_start_accepted(self):
        ring = self.expected['regions']['zrg_0002'][1]['coordinates'][0]
        for offset in range(len(ring) - 1):
            with self.subTest(offset=offset):
                self.candidate['regions']['zrg_0002'][1]['coordinates'][0] = rotate_closed(ring, offset)
                self.assertTrue(run_actual_guard(self.expected, self.candidate))

    def test_inner_ring_cyclic_start_accepted(self):
        for rid, (_, geometry) in self.expected['regions'].items():
            for hole_index, ring in enumerate(geometry['coordinates'][1:], 1):
                with self.subTest(region=rid, hole=hole_index):
                    self.candidate = copy.deepcopy(self.expected)
                    self.candidate['regions'][rid][1]['coordinates'][hole_index] = rotate_closed(ring, 1)
                    self.assertTrue(run_actual_guard(self.expected, self.candidate))

    def test_coordinate_change_rejected(self):
        self.candidate['regions']['zrg_0002'][1]['coordinates'][0][3][0] += 0.01
        self.check_rejected()

    def test_outer_winding_change_rejected(self):
        self.candidate['regions']['zrg_0002'][1]['coordinates'][0].reverse()
        self.check_rejected()

    def test_inner_winding_change_rejected(self):
        rid = next(k for k, v in self.candidate['regions'].items() if len(v[1]['coordinates']) > 1)
        self.candidate['regions'][rid][1]['coordinates'][1].reverse()
        self.check_rejected()

    def test_collinear_vertex_added_rejected(self):
        ring = self.candidate['regions']['zrg_0002'][1]['coordinates'][0]
        a, b = ring[:2]
        ring.insert(1, [(a[0] + b[0]) / 2, (a[1] + b[1]) / 2])
        self.check_rejected()

    def test_vertex_removed_rejected(self):
        self.candidate['regions']['zrg_0002'][1]['coordinates'][0].pop(1)
        self.check_rejected()

    def test_hole_added_rejected(self):
        self.candidate['regions']['zrg_0002'][1]['coordinates'].append(
            [[50, 1], [50, 2], [51, 2], [51, 1], [50, 1]])
        self.check_rejected()

    def test_hole_removed_rejected(self):
        rid = next(k for k, v in self.candidate['regions'].items() if len(v[1]['coordinates']) > 1)
        self.candidate['regions'][rid][1]['coordinates'].pop()
        self.check_rejected()

    def test_region_id_changed_rejected(self):
        self.candidate['regions']['zrg_9999'] = self.candidate['regions'].pop('zrg_0002')
        self.check_rejected()

    def test_other_ids_and_references_rejected(self):
        mutations = [
            lambda m: m['places'].update(A001='plc_9999'),
            lambda m: m['nodes'].update({'0.00,0.00': 'nod_9999'}),
            lambda m: m['edges'][next(iter(m['edges']))].__setitem__(0, 'nod_9999'),
            lambda m: m['accessPoints'][next(iter(m['accessPoints']))].__setitem__(0, 'plc_9999'),
        ]
        for index, mutate in enumerate(mutations):
            with self.subTest(mutation=index):
                self.candidate = copy.deepcopy(self.expected)
                mutate(self.candidate)
                self.check_rejected()

    def test_zone_metadata_change_rejected(self):
        self.candidate['regions']['zrg_0002'][0] = 'zone_a'
        self.check_rejected()

    def test_root_metadata_change_rejected(self):
        self.candidate['status'] = 'REPLACED'
        self.check_rejected()

    def test_extra_metadata_rejected(self):
        self.candidate['regions']['zrg_0002'][1]['unexpected'] = True
        self.check_rejected()

    def test_geometry_type_change_rejected(self):
        self.candidate['regions']['zrg_0002'][1]['type'] = 'MultiPolygon'
        self.check_rejected()

    def test_unclosed_ring_rejected(self):
        self.candidate['regions']['zrg_0002'][1]['coordinates'][0].pop()
        self.check_rejected()

    def test_topology_changed_by_reordered_vertices_rejected(self):
        ring = self.candidate['regions']['zrg_0002'][1]['coordinates'][0]
        ring[1], ring[3] = ring[3], ring[1]
        self.check_rejected()


if __name__ == '__main__':
    unittest.main()
