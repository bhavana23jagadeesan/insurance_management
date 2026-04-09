import sys

path = r'c:\Users\Welcome\Desktop\java_1\src\InsuranceWebApp.java'
with open(path, 'r', encoding='utf-8') as f:
    lines = f.readlines()

new_lines = []
for line in lines:
    if 'boolean success = new InsuranceDAO().registerCustomer(name, email, user, pass, age, disease);' in line:
        indent = line[:line.find('boolean')]
        new_lines.append(f'{indent}String ageStr = extractValue(body, "age");\n')
        new_lines.append(f'{indent}int age = ageStr.isEmpty() ? 0 : Integer.parseInt(ageStr);\n')
        new_lines.append(f'{indent}String disease = extractValue(body, "disease");\n')
        new_lines.append(f'{indent}if (disease.isEmpty()) disease = "None";\n')
        new_lines.append(f'{indent}String result = new InsuranceDAO().registerCustomer(name, email, user, pass, age, disease);\n')
    elif 'if (success) {' in line and 'RegisterHandler' in "".join(lines[max(0, new_lines.__len__()-20):new_lines.__len__()]): # Very basic context check
         # This check is fragile, let's just look for the specific lines around the RegisterHandler
         new_lines.append(line.replace('if (success) {', 'if ("SUCCESS".equals(result)) {'))
    elif 'sendResponse(exchange, 400, "{\\"status\\":\\"error\\", \\"message\\":\\"Registration failed.\\"}")' in line:
        indent = line[:line.find('sendResponse')]
        new_lines.append(f'{indent}sendResponse(exchange, 400, "{{\\"status\\":\\"error\\", \\"message\\":\\"" + result + "\\"}}");\n')
    else:
        new_lines.append(line)

with open(path, 'w', encoding='utf-8') as f:
    f.writelines(new_lines)
print("File updated successfully")
