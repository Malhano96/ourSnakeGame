Set shell = CreateObject("WScript.Shell")
Set fso = CreateObject("Scripting.FileSystemObject")

' Get the folder where this script is located
scriptPath = fso.GetParentFolderName(WScript.ScriptFullName)

' Build the classpath (bin folder + all jars in lib)
classpath = scriptPath & "\bin;" & scriptPath & "\lib\*"

' Run the game using JDK 25's javaw (no console window)
shell.Run """C:\Program Files\Java\jdk-25.0.2\bin\javaw"" --enable-native-access=ALL-UNNAMED -cp """ & classpath & """ snakeplus.Main", 0, False