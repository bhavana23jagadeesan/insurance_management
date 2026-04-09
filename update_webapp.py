import sys

path = r'c:\Users\Welcome\Desktop\java_1\src\InsuranceWebApp.java'
with open(path, 'r', encoding='utf-8') as f:
    lines = f.readlines()

new_lines = []
for line in lines:
    if 'boolean success = new InsuranceDAO().registerCustomer(name, email, user, pass);' in line:
        indent = line[:line.find('boolean')]
        new_lines.append(f'{indent}int age = Integer.parseInt(extractValue(body, "age"));\n')
        new_lines.append(f'{indent}String disease = extractValue(body, "disease");\n')
        new_lines.append(f'{indent}boolean success = new InsuranceDAO().registerCustomer(name, email, user, pass, age, disease);\n')
    elif 'sendResponse(exchange, 200, "{\\"status\\":\\"success\\", \\"customerId\\":" + parts[0] + ", \\"role\\":\\"" + parts[1] + "\\"}")' in line:
        indent = line[:line.find('sendResponse')]
        new_lines.append(f'{indent}sendResponse(exchange, 200, "{{\\"status\\":\\"success\\", \\"customerId\\":" + parts[0] + ", \\"role\\":\\"" + parts[1] + "\\", \\"name\\":\\"" + parts[2] + "\\"}}");\n')
    else:
        new_lines.append(line)

with open(path, 'w', encoding='utf-8') as f:
    f.writelines(new_lines)
print("File updated successfully")
