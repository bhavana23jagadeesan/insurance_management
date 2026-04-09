import sys

path = r'c:\Users\Welcome\Desktop\java_1\src\InsuranceWebApp.java'
with open(path, 'r', encoding='utf-8') as f:
    lines = f.readlines()

new_lines = []
for line in lines:
    if 'sendResponse(exchange, 200, "{\\"status\\":\\"success\\", \\"customerId\\":" + parts[0] + ", \\"role\\":\\"" + parts[1] + "\\", \\"name\\":\\"" + parts[2] + "\\"}")' in line:
        indent = line[:line.find('sendResponse')]
        new_lines.append(f'{indent}sendResponse(exchange, 200, "{{\\"status\\":\\"success\\", \\"customerId\\":" + parts[0] + ", \\"role\\":\\"" + parts[1] + "\\", \\"name\\":\\"" + parts[2] + "\\", \\"isEligible\\":" + parts[3] + "}}");\n')
    else:
        new_lines.append(line)

with open(path, 'w', encoding='utf-8') as f:
    f.writelines(new_lines)
print("File updated successfully")
