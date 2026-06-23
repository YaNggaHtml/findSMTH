FROM node:22-alpine

WORKDIR /app

COPY package.json package-lock.json* ./
RUN npm install --omit=dev

COPY src ./src

ENV NODE_ENV=production
ENV PORT=3000
ENV DATABASE_PATH=./data/findsmth.db
ENV UPLOAD_DIR=./data/uploads

EXPOSE 3000

CMD ["node", "src/index.js"]
