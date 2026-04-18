# Common habiTv tasks (https://github.com/casey/just)
# Uses the Maven Wrapper so the Maven version matches CI and docs.

mvnw := if os() == "windows" { "mvnw.cmd" } else { "./mvnw" }

default:
	@just --list

mvn *ARGS:
	{{mvnw}} {{ARGS}}

verify:
	{{mvnw}} -U clean verify

verify-skip-tests:
	{{mvnw}} -U -DskipTests clean verify

package-installer:
	{{mvnw}} -pl application/habiTv-package package

integration:
	{{mvnw}} -Pintegration verify
