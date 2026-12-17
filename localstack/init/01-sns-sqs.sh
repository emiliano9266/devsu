#!/bin/sh
set -e

TOPIC_ARN=$(awslocal sns create-topic --name customer-events --query TopicArn --output text)
QUEUE_URL=$(awslocal sqs create-queue --queue-name account-customer-events --query QueueUrl --output text)
QUEUE_ARN=$(awslocal sqs get-queue-attributes --queue-url "$QUEUE_URL" --attribute-names QueueArn --query Attributes.QueueArn --output text)

awslocal sns subscribe --topic-arn "$TOPIC_ARN" --protocol sqs --notification-endpoint "$QUEUE_ARN" --attributes RawMessageDelivery=true

echo "SNS topic $TOPIC_ARN -> SQS queue $QUEUE_ARN"
