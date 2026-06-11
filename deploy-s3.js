const { S3Client, PutObjectCommand } = require('@aws-sdk/client-s3');
const fs = require('fs');
const path = require('path');

let credentials = {
  region: process.env.AWS_REGION || 'us-east-2',
  accessKeyId: process.env.AWS_ACCESS_KEY_ID,
  secretAccessKey: process.env.AWS_SECRET_ACCESS_KEY,
  bucket: process.env.AWS_S3_BUCKET || 'amzon-669828369915-us-east-2-an'
};

const credentialsPath = path.join(__dirname, 'aws-credentials.json');
if (fs.existsSync(credentialsPath)) {
  try {
    const localCreds = JSON.parse(fs.readFileSync(credentialsPath, 'utf8'));
    credentials = { ...credentials, ...localCreds };
  } catch (e) {
    console.warn('Advertencia: No se pudo parsear aws-credentials.json', e.message);
  }
}

const s3Client = new S3Client({
  region: credentials.region,
  credentials: {
    accessKeyId: credentials.accessKeyId,
    secretAccessKey: credentials.secretAccessKey
  }
});

const BUCKET = credentials.bucket;
const DIST_DIR = path.join(__dirname, 'workflow-frontend/dist/workflow-frontend/browser');

function getContentType(filePath) {
  const ext = path.extname(filePath).toLowerCase();
  switch (ext) {
    case '.html': return 'text/html; charset=utf-8';
    case '.css': return 'text/css; charset=utf-8';
    case '.js': return 'application/javascript; charset=utf-8';
    case '.json': return 'application/json; charset=utf-8';
    case '.ico': return 'image/x-icon';
    case '.png': return 'image/png';
    case '.jpg': return 'image/jpeg';
    case '.svg': return 'image/svg+xml';
    default: return 'application/octet-stream';
  }
}

async function uploadDir(dirPath) {
  const files = fs.readdirSync(dirPath);
  for (const file of files) {
    const filePath = path.join(dirPath, file);
    const stat = fs.statSync(filePath);
    if (stat.isDirectory()) {
      await uploadDir(filePath);
    } else {
      const relativePath = path.relative(DIST_DIR, filePath).replace(/\\/g, '/');
      const fileContent = fs.readFileSync(filePath);
      
      console.log(`Subiendo ${relativePath} a S3...`);
      await s3Client.send(new PutObjectCommand({
        Bucket: BUCKET,
        Key: relativePath,
        Body: fileContent,
        ContentType: getContentType(filePath)
      }));
    }
  }
}

async function run() {
  try {
    console.log(`Iniciando subida al bucket S3: ${BUCKET}...`);
    await uploadDir(DIST_DIR);
    console.log('¡Exito! El frontend se subio correctamente a S3.');
  } catch (error) {
    console.error('Error al subir archivos a S3:', error);
  }
}

run();
