terraform {
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }
}

provider "aws" {
  region                      = "us-east-1"
  access_key                  = "test"
  secret_key                  = "test"
  skip_credentials_validation = true
  skip_metadata_api_check     = true
  skip_requesting_account_id  = true
  s3_use_path_style           = true

  endpoints {
    s3  = "http://localhost:4566"
    iam = "http://localhost:4566"
    ec2 = "http://localhost:4566"
  }
}

resource "aws_s3_bucket" "devops_artifacts" {
  bucket = "devops-manager-artifacts"
}

resource "aws_iam_user" "devops_user" {
  name = "devops-manager-user"
}

resource "aws_instance" "devops_server" {
  ami           = "ami-12345678"
  instance_type = "t2.micro"

  tags = {
    Name = "devops-manager-server"
  }
}
