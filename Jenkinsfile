@Library(["pluk-jenkins-cicd-library", "jenkins-pipeline-library"]) _

def deploymentMapping = [
  'dev': ['name': 'pluk-claims-management', 'appRef': 'ntibul', 'location': 'az1']
]

defaultPipeline(
  DEPLOYMENT_MAPPING: deploymentMapping,
  E_IMAGE: "dq-prdc",
  E_DEPLOYMENT_NAME: "dqm-prdc",
  E_AR_NAME: "docker-pluk-common"
)
