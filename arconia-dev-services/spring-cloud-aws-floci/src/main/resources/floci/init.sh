#!/bin/sh
# The AWS resources the application expects. Floci creates them before the application starts.
aws dynamodb create-table --table-name book \
  --attribute-definitions AttributeName=id,AttributeType=S \
  --key-schema AttributeName=id,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST
aws sqs create-queue --queue-name dust-readings
aws s3 mb s3://magisterium-archives
