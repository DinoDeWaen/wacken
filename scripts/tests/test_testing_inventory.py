"""Inventory source definitions, actual invocations and honest mapping gaps."""
import json
from pathlib import Path
import sys
import tempfile
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from testing_inventory import build_inventory, inventory_html


class InventoryTest(unittest.TestCase):
    def fixture(self, root):
        sources = {
            'domain/src/test/java/demo/RatingTest.java': '''package demo;
class RatingTest {
 // @Test void commentIsNotATest() {}
 String example = "@Test void stringIsNotATest() {}";
 @org.junit.jupiter.api.Test void saves() {}
 @ParameterizedTest @ValueSource(ints={1,2}) void rejects(int value) {}
}''',
            'app/src/androidTest/java/demo/ScreenTest.java': 'package demo; class ScreenTest { public void testOpen() {} private void helper() {} }',
            'scripts/tests/test_probe.py': 'import unittest\nclass Probe(unittest.TestCase):\n def test_retry(self): pass\n',
            'scripts/tests/groma-gate.test.ts': 'test("rejects drift", () => {});',
            'backend/flyway/tests/creation.sql': "-- Failure rollback\nDO $$ BEGIN RAISE EXCEPTION 'fixture'; END $$;",
            'application/src/qaTest/resources/features/rating.feature': '@case-save\nScenario: Saved rating\n When save\n Then stored\n',
        }
        for source, text in sources.items():
            path=root/source; path.parent.mkdir(parents=True, exist_ok=True); path.write_text(text)
        manifest={'schemaVersion':1,'features':[{'id':'ratings','name':'Band ratings','tasks':['TASK-9']}],
                  'sources':{source:{'level':'unit','featureIds':['ratings'],'rationale':'Reviewed fixture boundary'} for source in sources}}
        manifest['sources']['app/src/androidTest/java/demo/ScreenTest.java']['level']='native-device'
        catalog={'cases':[{'caseId':'case-save','name':'Saved rating','source':'application/src/qaTest/resources/features/rating.feature',
                           'scenario':'Saved rating','level':'application-component','featureIds':['ratings'], 'automation':'cucumber','status':'active', 'criteria':[]}]}
        return manifest,catalog

    def test_definitions_are_separate_from_parameterized_and_variant_invocations(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp); manifest,catalog=self.fixture(root)
            run={'recordId':'fixture-run','suite':'domain','currentSource':True,'startedAt':'2026-10-28',
                 'environment':'Fixture JVM','source':{'sha':'a'*40},'cases':[
                     {'caseId':'demo.RatingTest#rejects(int)[1]','name':'rejects(int)[1]','status':'passed'},
                     {'caseId':'demo.RatingTest#rejects(int)[2]','name':'rejects(int)[2]','status':'failed'},
                     {'caseId':'unknown.Class#lost()','name':'lost()','status':'passed'}]}
            data=build_inventory(root,catalog,{'runs':[run]},manifest)
            self.assertEqual(7,len(data['definitions']))
            self.assertEqual(3,len(data['observations']))
            source=[d for d in data['definitions'] if d['name']=='rejects'][0]
            self.assertEqual(2,len(source['observations']))
            self.assertEqual('failed',source['result'])
            self.assertEqual(1,len(data['unmatchedObservations']))
            self.assertFalse(any(d['name'] in ('commentIsNotATest','stringIsNotATest','helper') for d in data['definitions']))
            self.assertEqual('not-run',next(d for d in data['definitions'] if d['name']=='testOpen')['result'])

    def test_new_unmapped_tests_and_stale_sources_are_visible_without_guessed_features(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp); manifest,catalog=self.fixture(root)
            source='domain/src/test/java/demo/NewTest.java'; (root/source).write_text('package demo; class NewTest { @Test void newRule() {} }')
            unsupported='scripts/tests/dynamic.test.ts'
            (root/unsupported).write_text('test.each([1,2])("dynamic", () => {});')
            manifest['sources']['deleted/Test.java']={'level':'unit','featureIds':['ratings'],'rationale':'Removed fixture'}
            data=build_inventory(root,catalog,{'runs':[]},manifest)
            new=next(d for d in data['definitions'] if d['name']=='newRule')
            self.assertEqual([],new['featureIds']); self.assertEqual('unmapped',new['mappingState'])
            self.assertIn('deleted/Test.java',data['staleMappings'])
            self.assertIn('unclassified',data['levels'])
            self.assertTrue(any(issue['source']==unsupported for issue in data['discoveryIssues']))

    def test_old_pass_does_not_become_current_and_invalid_mapping_is_rejected(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp); manifest,catalog=self.fixture(root)
            data=build_inventory(root,catalog,{'runs':[{'recordId':'old','suite':'bdd','currentSource':False,
                   'startedAt':'2026-10-28','environment':'fixture','source':{'sha':'a'*40},
                   'cases':[{'caseId':'case-save','name':'Saved rating','status':'passed'}]}]},manifest)
            self.assertEqual('stale',next(d for d in data['definitions'] if d['id']=='case-save')['result'])
            manifest['sources']['../outside.java']={'level':'unit','featureIds':['ratings']}
            with self.assertRaises(ValueError): build_inventory(root,catalog,{'runs':[]},manifest)

    def test_render_escapes_sources_and_exposes_levels_features_matrix_and_filters(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp); manifest,catalog=self.fixture(root)
            manifest['features'][0]['name']='<script>bad()</script>'
            data=build_inventory(root,catalog,{'runs':[]},manifest)
            html=inventory_html(data,lambda source:source)
            self.assertIn('Test level',html); self.assertIn('Feature × test level',html)
            self.assertIn('Filter all tests',html); self.assertIn('Mapping gaps',html)
            self.assertNotIn('<script>bad()</script>',html); self.assertIn('&lt;script&gt;',html)
            self.assertIn('not-run',html); self.assertIn('Source definitions',html)

    def test_changed_reviewed_source_requires_mapping_review(self):
        import hashlib
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp); manifest,catalog=self.fixture(root)
            source='domain/src/test/java/demo/RatingTest.java'
            manifest['sources'][source]['sourceSha256']=hashlib.sha256((root/source).read_bytes()).hexdigest()
            (root/source).write_text((root/source).read_text().replace('void saves()', 'void changed()'))
            data=build_inventory(root,catalog,{'runs':[]},manifest)
            self.assertIn(source,data['changedMappings'])
            self.assertEqual('review-needed',next(d for d in data['definitions'] if d['name']=='changed')['mappingState'])

    def test_outline_invocations_join_the_catalog_without_erasing_example_outcomes(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);manifest,catalog=self.fixture(root)
            run={'recordId':'outline-run','suite':'bdd','currentSource':True,'startedAt':'2026-12-07','source':{'sha':'a'*40},
                 'cases':[{'caseId':'case-save#example:2','catalogCaseId':'case-save','name':'Saved rating','status':'passed'},
                          {'caseId':'case-save#example:3','catalogCaseId':'case-save','name':'Saved rating','status':'failed'}]}
            data=build_inventory(root,catalog,{'runs':[run]},manifest)
            case=next(d for d in data['definitions'] if d['id']=='case-save')
            self.assertEqual(2,len(case['currentVariants']))
            self.assertEqual('failed',case['result'])
            self.assertEqual([],data['unmatchedObservations'])

    def test_duplicate_catalog_case_ids_are_rejected_before_results_can_be_misattributed(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp); manifest,catalog=self.fixture(root)
            catalog['cases'].append(dict(catalog['cases'][0],scenario='Different scenario'))
            with self.assertRaisesRegex(ValueError,'Duplicate catalog case'):
                build_inventory(root,catalog,{'runs':[]},manifest)

    def test_repository_inventory_mappings_are_reviewed_and_complete(self):
        root=Path(__file__).resolve().parents[2]
        data=build_inventory(root,json.loads((root/'testing/catalog.json').read_text()),{'runs':[]},
                             json.loads((root/'testing/test-map.json').read_text()))
        self.assertEqual([],data['discoveryIssues'])
        self.assertEqual([],data['staleMappings'])
        self.assertEqual([],data['staleTestMappings'])
        self.assertEqual([],data['changedMappings'],'Review changed test boundaries and feature associations before refreshing source hashes')
        self.assertEqual(0,data['stats']['mappingGaps'])
        self.assertGreater(data['stats']['definitions'],0)


if __name__=='__main__': unittest.main()
