@echo off
echo Installing Maven Wrapper...
curl -o mvn.zip https://dlcdn.apache.org/maven/maven-wrapper/3.2.0/maven-wrapper-3.2.0-bin.zip
powershell -Command "Expand-Archive -Path mvn.zip -DestinationPath . -Force"
del mvn.zip
echo Done.
