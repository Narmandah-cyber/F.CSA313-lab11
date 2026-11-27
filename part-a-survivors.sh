#!/bin/bash
# Хэсэг A-д зориулж ЭХНИЙ (starter) тестийн багцаар PIT-ийг дахин ажиллуулж,
# амьд үлдсэн мутант бүрийн мөрийн дугаар, төрлийг CSV-ээр гаргана.
# Одоогийн B2 тестийн файлыг түр хадгалаад төгсгөлд нь буцаана.

cd "$(dirname "$0")" || exit 1
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
T=src/test/java/mn/edu/must/sqat/ScholarshipCalculatorTest.java
STARTER=$(git log --format=%H --reverse | head -1)

cp "$T" /tmp/lab11-B2-test.java
git show "$STARTER:$T" > "$T" || { echo "Starter тест олдсонгүй"; exit 1; }
echo "Starter тестийн багцаар PIT ажиллуулж байна..."
mvn -q test-compile org.pitest:pitest-maven:mutationCoverage -DoutputFormats=HTML,CSV > /tmp/lab11-pit-a.log 2>&1
if [ -f target/pit-reports/mutations.csv ]; then
  cp target/pit-reports/mutations.csv results/pit-start-mutations.csv
  echo "CSV хадгалагдлаа: results/pit-start-mutations.csv"
else
  echo "!!! mutations.csv үүсээгүй"; tail -20 /tmp/lab11-pit-a.log
fi
cp /tmp/lab11-B2-test.java "$T"
echo "B2 тест сэргээгдлээ"

echo ""
echo "=== CSV-ийн эхний мөр (баганын дараалал) ==="
head -2 results/pit-start-mutations.csv
echo ""
echo "=== АМЬД (SURVIVED) мутантууд: мөр | мутатор ==="
grep SURVIVED results/pit-start-mutations.csv \
  | sed 's/org\.pitest\.mutationtest\.engine\.gregor\.mutators\.//; s/org\.pitest\.mutationtest\.engine\.gregor\.mutators\.experimental\.//' \
  | awk -F, '{print $4"\t"$3}' | sort -n | uniq -c
echo ""
echo "Нийт амьд: $(grep -c SURVIVED results/pit-start-mutations.csv)"
