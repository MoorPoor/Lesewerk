# Release review (maintainers)

The GPLv3 application source and build scripts are included. The publish_acknowledged input records a maintainer decision, not a certification of license compliance. The workflow now emits a review artifact even for private test builds.

1. Review `release-review/gradle-dependencies.txt`, `aar-entries.txt`, `apk-entries.txt`, `checksums.txt`, and extracted notices. These are evidence, not an automated legal determination.
2. Obtain matching notices/source provenance for the exact Sherpa 2.0.1 AAR, including the ONNX Runtime and statically linked dependencies; include applicable license/NOTICE texts. Upstream issue https://github.com/k2-fsa/sherpa-onnx/issues/4257 documents removal of eSpeak and Piper-phonemize but does not certify the AAR.
3. Review all resolved Gradle dependencies and llama.cpp b6000 and its bundled components. Provide corresponding source as required and include notices in distribution. Verify model cards, reference voice attribution and terms for the separately fetched models.
4. Check signing certificate continuity, verify APK and test updating without deleting data. Review public git history for accidentally committed secrets.
5. Only after completion confirm both workflow inputs. Release includes the signed APK and audit bundle; the matching Git tag provides app source. Do not treat the audit bundle alone as complete corresponding source.

## 0.7.0
The review artifact additionally includes resolved archive notices, upstream source snapshots and the app source. These do not prove exact native build provenance. ONNX Runtime and statically linked dependency versions and notices remain to be verified; These limitations remain documented.

## 0.7.2
CI verifies the supplier archive against the hash from Sherpa's ARM64 shared-library CMake file and compares the embedded runtime to the AAR. See `notices/ONNX-binary-provenance.txt` and `notices/ONNX-upstream-reference.txt`. A binary match is not proof of source provenance. Review the supplier notices, upstream reference texts and native dependency inventory before confirming the existing manual release gate. No automatic legal certification is made. The regular GitHub release (not a prerelease) is necessary for the existing `/releases/latest` updater.

## Publication decision
The Java dependency attribution and upstream PDFBox, Kotlin and coroutines notices are supplemented by CI. The ONNX supplier binary match was confirmed in the previous 0.7.2 review. Exact native source provenance and completeness of statutory notices remain uncertain. The acknowledgement is not a legal clearance. The release includes the review bundle and the source tag.

## 0.9.0
The regular build excludes the experimental HD native runtime and its additional ONNX library. CI checks the APK entries. Experimental source is retained for future development. The existing manual release acknowledgement and standard runtime provenance checks still apply; a successful CI build and same-certificate device update are required before publication.
