import sys

path = r'c:\Users\Welcome\Desktop\java_1\src\InsuranceWebApp.java'
with open(path, 'r', encoding='utf-8') as f:
    lines = f.readlines()

new_lines = []
skip = False
for i in range(len(lines)):
    if 'int age = Integer.parseInt(extractValue(body, "age"));' in lines[i]:
        continue
    if 'String disease = extractValue(body, "disease");' in lines[i] and 'String ageStr' in lines[i+1]:
        continue
    new_lines.append(lines[i])

with open(path, 'w', encoding='utf-8') as f:
    f.writelines(new_lines)
print("File updated successfully")
