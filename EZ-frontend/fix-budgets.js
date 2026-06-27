const fs = require('fs');
const path = require('path');

function fixBudgets(filePath) {
    if (!fs.existsSync(filePath)) {
        console.log('File not found: ' + filePath);
        return;
    }
    console.log('Fixing budgets for: ' + filePath);
    let data = fs.readFileSync(filePath, 'utf8');
    let json = JSON.parse(data);
    
    function traverse(obj) {
        if (typeof obj !== 'object' || obj === null) return;
        if (Array.isArray(obj.budgets)) {
            obj.budgets.forEach(b => {
                if (b.type === 'initial') {
                    b.maximumWarning = '5mb';
                    b.maximumError = '10mb';
                } else if (b.type === 'anyComponentStyle') {
                    b.maximumWarning = '500kb';
                    b.maximumError = '1mb';
                }
            });
        }
        for (let key in obj) {
            traverse(obj[key]);
        }
    }
    
    traverse(json);
    fs.writeFileSync(filePath, JSON.stringify(json, null, 2), 'utf8');
}

fixBudgets(path.join(__dirname, 'EZ-Front_Office', 'angular.json'));
fixBudgets(path.join(__dirname, 'EZ-Back_Office', 'angular.json'));
console.log('Done.');
