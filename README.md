# BPMNChecker, Distribution Analysis, and Repair Experiment

This repository contains the following 3 parts:

1. **Checker**: a Java program that checks a BPMN process model in Mermaid notation and reports its structural errors.
2. **Distribution Analysis**: a Jupyter notebook that computes the numbers, produces the tables and figures for the distribution analysis and for the repair experiment from the reports of the checker
3. **Repair Experiment**: Python scripts that send models to an LLM for repair.

## Structure

| Path                         | Content                                               |
|------------------------------|-------------------------------------------------------|
| `src/main/java/org/example/` | *code* of the checker                                 |
| `src/test/`                  | unit tests                                            |
| `src/Dataset/`               | place for the dataset                                 |
| `Distribution_Analysis/`     | notebook of the distribution analysis                 |
| `Repair_Experiment/`         | scripts, prompts and results of the repair experiment |

## Checker

### Requirements

- JDK 17 to 21 (tested only with JDK 17)

### Build and Test

```bash
./gradlew build
```

This runs 52 unit tests and ends with `BUILD SUCCESSFUL`.

### Check One Model (single mode)

```bash
./gradlew run --args="<path to the target model file>"
```

The JSON report is printed to the console. 

The exit code:


| Exit code | Meaning                     |
|-----------|-----------------------------|
| 0         | Model successfully analyzed |
| 1         | Another failure             |
| 2         | Input not supported         |


Example:

```bash
./gradlew run --args="src/test/resources/models/GTW-03.txt"
```

The report contains 2 issues: GTW-03 and AND-01.

### Check Whole Dataset (Batch mode)

```bash
./gradlew run --args="<input folder> <output folder>"
```

The program reads all `.txt` files in every first-level subfolder of the input folder. Files directly in the input folder and files in deeper folders are not read.

The dataset is not part of this repository. Its subset folders can be copied into `src/Dataset/`. Then run:

```bash
./gradlew run --args="src/Dataset output"
```

The last line of the terminal output should be:

```text
Finished. Total Number: xx, Unsupported files Number: xx, Processing failures: xx, Clean Files: xx, Total issues: xx.
```

The folder `output` then contains `result.csv` and one JSON report for each of the 282 analyzed models. Use an empty output folder for each run.

### Input Notation

The supported notation is described in Thesis Chapter 4. An example (should be saved in `.txt` file):

```text
graph LR
    0:startevent:((s)) --> 1:task:(A)
    1:task:(A) --> 2:exclusivegateway:{x}
    2:exclusivegateway:{x} -->|a| 3:task:(B)
    2:exclusivegateway:{x} -->|b| 4:exclusivegateway:{x}
    3:task:(B) --> 4:exclusivegateway:{x}
    4:exclusivegateway:{x} --> 5:endevent:(((e)))
```

## Distribution Analysis

The notebook `distribution.ipynb` computes the numbers, produces tables and figures.

### Requirements

- Python 3.9 or newer
- the packages in `requirements.txt`
- the dataset in `src/Dataset/`
- the reports (`result.csv` file) of the checker in `output/` 

### Usage

```bash
cd Distribution_Analysis
python3 -m venv .venv
source .venv/bin/activate
pip3 install -r requirements.txt
```

The notebook reads `result.csv` files by fixed paths. The paths in the notebook have to be changed before using. Open `distribution.ipynb` and run all cells. The tables (`.csv`) and figures (`.png`) are written to `distribution_result/`.

## Repair Experiment

| Path (under folder `/Repair_Experiment`) | Content                                                                  |
| ---------------------------------------- | ------------------------------------------------------------------------ |
| `CPEE_Repair_Single.py`                  | repairs one model                                                        |
| `CPEE_Repair_Batch.py`                   | repairs all models in `models/gpt-4o/`                                   |
| `Prompts/`                               | the 2 prompts, with placeholders for the lines of the original prompt    |
| `models/`                                | place for the models, the reports of the checker and the repaired models |

The folders in `models/` are empty. 

### Requirements

- Python 3.9 or newer
- Package `requests`
- access to the LLM endpoint (variable `url` in `CPEE_Repair_Single.py`)
- the material of the dataset. It is not part of this repository:

| Folder                                  | Put here                                                         |
| --------------------------------------- | ---------------------------------------------------------------- |
| `Prompts/`                              | the lines of the original prompt, in place with the placeholders |
| `models/gpt-4o/<subset>/`               | the 50 models of the experiment                                  |
| `models/gpt-4o-output/<subset>/`        | the reports of the checker for the dataset                       |
| `models/process_descriptions/<subset>/` | the process descriptions                                         |

### Usage

#### Repair one model

Set `ss` (subset), `f_name` (file name of the model) and repair condition `kind` (`"general"` or `"report"`) at the end of `CPEE_Repair_Single.py`. Then run:

```bash
python3 CPEE_Repair_Single.py
```

#### Repair all models:

The selected models that are going to be repaired should be put under the folder `models/gpt-4o`.

Set `condition` at the top of `CPEE_Repair_Batch.py` to `"general"` or `"report"`. Then run:

```bash
python3 CPEE_Repair_Batch.py
```

**Note**: A model that already has a repaired file in `models/repair-gpt4o-output/<condition>/` will be skipped.

### Check the repaired models again

Run these commands in the root folder of the repository to check the repaired model with checker. They need the 50 models in `models/gpt-4o/` and the repaired models in `models/repair-gpt4o-output/`.

```bash
./gradlew run --args="Repair_Experiment/models/gpt-4o Repair_Experiment/models/gpt-4o/output"
./gradlew run --args="Repair_Experiment/models/repair-gpt4o-output/general Repair_Experiment/models/repair-gpt4o-output/general/output"
./gradlew run --args="Repair_Experiment/models/repair-gpt4o-output/report Repair_Experiment/models/repair-gpt4o-output/report/output"
```

Each command writes its reports to the folder `output/` inside the input folder. The notebook reads the three files `result.csv` from there. 

## GenAI declaration

ChatGPT (Luna 5.6-6, Sol 5.6-6.1) and Claude (Sonnet 4.6, Opus 4.8) were used as learning advisor during the implementation:

1. Explain syntax, classes, methods and libraries of Java and Python (e.g. File, exception handling, regular expression, Gson, glob, parameters of data analysis and plotting functions in the notebook)
2. Suggest suitable libraries and method for some specific tasks (e.g. Gson for JSON export, writing CSV files)
3. Check some pieces of code written by the author for correctness (Mainly for new-learned syntax used for Gson, CSV, notebook, reading/writing/processing File in Java and Python)
4. For JSON-export design advice: the use of separate data classes (`JsonNode`, `JsonEdge`) for the JSON-report follows an AI suggestion given while asking for Gson advice. The classes themselves were implemented by the author.

Some individual statements and expressions follow explanations or examples given by these tools. No complete methods, classes, scripts or larger code  blocks were generated by AI. AI code completion by IDE was never used in this project. The design, structure and implementation of the checker (including its test classes), the notebook and the scripts of the repair experiment are the author's own work.

As part of the repair experiment, GPT-4o was used as the object of study to generate the repaired models (See Chapter 5).

The author has reviewed all AI-assisted content and take full responsibility for the submitted work.






