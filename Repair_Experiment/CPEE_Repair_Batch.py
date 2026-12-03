import glob
import os
from CPEE_Repair_Single import model_path, repair_file

condition = "general"
subsets = ["domains", "mad150", "pet", "realset", "sapsam"]

for subset in subsets:

    for report_file in sorted(glob.glob(model_path + subset + "/*.txt")):
        file_name = os.path.basename(report_file)

        result = repair_file(subset, file_name, condition)

        print(condition, subset, file_name, result)
