const fs = require('fs');
const file = 'v2/postman/collection.json';
const data = JSON.parse(fs.readFileSync(file, 'utf8'));

['success', 'step1', 'step2', 'step3', 'step4'].forEach(name => {
    if (!data.item.find(i => i.name === name)) {
        data.item.push({
            name: name,
            item: [{
                name: 'Health Check',
                request: {
                    method: 'GET',
                    header: [],
                    url: { raw: 'http://localhost:8080/manage/health', protocol: 'http', host: ['localhost'], port: '8080', path: ['manage', 'health'] }
                }
            }]
        });
    }
});

fs.writeFileSync(file, JSON.stringify(data, null, 2));
fs.copyFileSync(file, 'postman/collection.json');
console.log('✅ Successfully added missing folders!');
